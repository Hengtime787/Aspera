#!/usr/bin/env python3
"""
High-performance procedural synthetic dataset generator for weather NER,
formatted directly for `crfsuite learn` CLI.

Generates coherent, diverse weather forecasts, conversational queries, alerts,
and hard-negative sentences, extracts rich lexical/contextual/gazetteer
features, and streams BIO-tagged lines to disk with minimal memory usage.
"""

import argparse
import os
import random
import re
import time
from typing import Dict, List, Tuple

# ---------------------------------------------------------------------------
# 1. Domain Gazetteers & Feature Constants
# ---------------------------------------------------------------------------

UNITS = frozenset({
    "mph", "knots", "knot", "kts", "km/h", "kph", "m/s",
    "degrees", "degree", "deg", "f", "c", "°f", "°c", "°",
    "inches", "inch", "in", "feet", "foot", "ft", "cm", "mm",
    "%", "percent", "mb", "hpa", "inhg",
})

TIME_WORDS = frozenset({
    "today", "tonight", "tomorrow", "yesterday", "now", "currently",
    "morning", "afternoon", "evening", "night", "overnight", "midday", "noon", "midnight",
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
    "mon", "tue", "wed", "thu", "fri", "sat", "sun",
    "weekend", "week", "day", "days", "hour", "hours", "am", "pm",
    "early", "late", "dawn", "dusk", "sunrise", "sunset",
})

DIRECTIONS = frozenset({
    "n", "s", "e", "w", "ne", "nw", "se", "sw",
    "nne", "nnw", "sse", "ssw", "ene", "ese", "wnw", "wsw",
    "north", "south", "east", "west",
    "northeast", "northwest", "southeast", "southwest",
    "northern", "southern", "eastern", "western",
    "northeasterly", "northwesterly", "southeasterly", "southwesterly",
    "onshore", "offshore", "upslope", "downslope",
})

PUNCT_SET = frozenset(list(".,!?;:'\"()[]{}–—-/\\@#$%^&*+=~`|<>"))

# Precompiled regexes for speed
TOKEN_RE = re.compile(
    r"""
    \d{1,2}:\d{2}(?:\s*[ap]\.?m\.?)?      # Times like 3:30, 5:00 PM
    | -?\d+(?:\.\d+)?°[FCfc]?             # Temps like -5°F, 32°C, 72°
    | -?\d+(?:\.\d+)?%                    # Percentages like 80%
    | \d+(?:\.\d+)?-\d+(?:\.\d+)?         # Numeric ranges like 10-15, 60-65
    | -?\d+(?:,\d{3})*(?:\.\d+)?          # Numbers with optional commas/decimals
    | [A-Za-z]+(?:['’][A-Za-z]+)+         # Contractions like gonna, isn't, it's
    | [A-Za-z]+                           # Words
    | [^\sA-Za-z0-9]                      # Single punctuation symbols
    """,
    re.VERBOSE,
)

DIGIT_RE = re.compile(r"\d")


def escape_crfsuite(text: str) -> str:
    """Escape backslashes and colons per CRFsuite CLI specification."""
    return text.replace("\\", "\\\\").replace(":", "\\:")


def get_word_shape(token: str) -> str:
    """Compute collapsed word shape (e.g., 'Missoula' -> 'Xx', '-5°F' -> '-d°X')."""
    chars = []
    prev = ""
    for ch in token:
        if "A" <= ch <= "Z":
            c = "X"
        elif "a" <= ch <= "z":
            c = "x"
        elif "0" <= ch <= "9":
            c = "d"
        else:
            c = ch
        if c != prev or c not in ("X", "x", "d"):
            chars.append(c)
            prev = c
    return "".join(chars)


def tokenize(text: str) -> List[str]:
    """Fast regex tokenizer preserving punctuation, times, units, and contractions."""
    return TOKEN_RE.findall(text)


# ---------------------------------------------------------------------------
# 2. Rich Vocabulary & Meteorological Coherent Pools
# ---------------------------------------------------------------------------

LOCATIONS = [
    "Missoula", "Bozeman", "Billings", "Helena", "Kalispell", "Great Falls",
    "Seattle", "Portland", "Denver", "Boulder", "Salt Lake City", "Chicago",
    "Minneapolis", "Boston", "New York", "Miami", "Austin", "Phoenix",
    "San Francisco", "Anchorage", "Fairbanks", "the valley floor",
    "northern Montana", "western Washington", "eastern Colorado",
    "downtown", "midtown", "the metro area", "the foothills",
    "along the coast", "the coastline", "the interstate corridor",
    "elevations above 6,000 feet", "above 5,000 feet", "mountain passes",
    "the Bitterroot Valley", "Flathead Lake", "Glacier Park",
    "the north side of town", "the airport", "suburban areas",
    "the tri-state area", "the Pacific Northwest", "the Front Range",
]

TIMES = [
    "now", "right now", "currently", "at the moment",
    "this morning", "this afternoon", "this evening", "tonight", "overnight",
    "tomorrow", "tomorrow morning", "tomorrow afternoon", "tomorrow night",
    "by 5:00 PM", "around 3:30", "after 8:00 AM", "before midnight",
    "until 6:00 AM", "through Friday afternoon", "through Sunday evening",
    "over the weekend", "this weekend", "next week", "early next week",
    "next Tuesday", "on Wednesday", "by Thursday morning", "Friday night",
    "later today", "later tonight", "the next 24 hours", "the next few days",
    "at dawn", "around sunset", "by midday", "into early tomorrow",
]

# Regimes ensure meteorological coherence (no 95°F blizzards)
REGIMES: Dict[str, Dict[str, List[str]]] = {
    "arctic_winter": {
        "temps": [
            "-15°F", "-8 degrees", "-5°F", "below zero", "10 below",
            "single digits", "around 5 degrees", "highs near 12",
            "lows around -10", "wind chills near -25", "bitterly cold",
            "frigid", "subzero", "14°F", "-20C",
        ],
        "precips": [
            "heavy snow", "blizzard conditions", "blowing snow",
            "6 to 10 inches of snow", "over a foot of snow",
            "light snow showers", "lake-effect snow", "powder",
            "whiteout conditions", "flurries", "snow squalls",
        ],
        "winds": [
            "gusts up to 45 mph", "25 to 35 mph winds", "brisk north winds",
            "15-25 knot winds", "howling winds at 40 mph", "strong gusts",
            "blustery", "windy", "NW winds at 20 mph",
        ],
        "skies": [
            "overcast", "whiteout", "heavy cloud cover", "gray skies",
            "mostly cloudy", "clearing skies", "frigid sunshine",
        ],
        "alerts": [
            "Blizzard Warning", "Winter Storm Warning", "Wind Chill Advisory",
            "Wind Chill Warning", "Winter Weather Advisory", "Extreme Cold Warning",
        ],
        "advice": [
            "bundle up", "stay off the roads", "wear heavy layers",
            "cover exposed skin", "watch for black ice", "drip your faucets",
        ],
    },
    "chilly_shoulder": {
        "temps": [
            "34 degrees", "low 30s", "mid-30s", "upper 30s", "42°F",
            "around 40", "chilly", "crisp", "freezing", "near freezing",
            "4°C", "2 degrees Celsius", "dropping to 28 tonight",
        ],
        "precips": [
            "cold rain", "freezing drizzle", "a wintry mix", "sleet",
            "light rain", "scattered showers", "patchy frost",
            "a dusting of snow", "40% chance of rain", "drizzle",
        ],
        "winds": [
            "light breeze", "10-15 mph winds", "breezy", "gusty at times",
            "east winds around 12 mph", "calm", "light and variable winds",
        ],
        "skies": [
            "partly cloudy", "mostly cloudy", "overcast", "dense fog",
            "patchy morning fog", "broken clouds", "filtered sunshine",
        ],
        "alerts": [
            "Frost Advisory", "Freeze Warning", "Dense Fog Advisory",
            "Winter Weather Advisory",
        ],
        "advice": [
            "bring a jacket", "grab a light coat", "cover your plants",
            "drive carefully in the fog", "you'll need a sweater",
        ],
    },
    "mild_pleasant": {
        "temps": [
            "68 degrees", "72 degrees", "low 70s", "mid-70s", "65°F",
            "21C", "mild", "pleasant", "comfortable", "warm",
            "highs in the upper 60s", "cooling to 52 tonight",
        ],
        "precips": [
            "dry conditions", "no rain expected", "10% chance of a stray shower",
            "brief sprinkle", "dry",
        ],
        "winds": [
            "light breeze", "5 to 10 mph winds", "calm", "gentle west breeze",
            "barely any wind", "light southerly winds",
        ],
        "skies": [
            "sunny", "mostly sunny", "clear skies", "partly cloudy",
            "blue skies", "abundant sunshine", "fair weather", "mostly clear",
        ],
        "alerts": [
            "Air Quality Alert",
        ],
        "advice": [
            "great weather for a hike", "enjoy the sunshine", "no umbrella needed",
            "perfect patio weather", "leave the coat at home",
        ],
    },
    "hot_summer": {
        "temps": [
            "92 degrees", "98°F", "triple digits", "103 degrees", "mid-90s",
            "upper 80s", "35C", "scorching", "sweltering", "muggy",
            "humid", "heat index near 105", "stifling heat",
        ],
        "precips": [
            "scattered thunderstorms", "severe thunderstorms", "heavy downpours",
            "isolated afternoon storms", "hail", "flash flooding",
            "80% chance of showers", "pouring", "torrential rain",
            "a quick cloudburst", "dry lightning",
        ],
        "winds": [
            "gusts up to 50 mph", "damaging winds", "hot southwest winds",
            "15-20 mph breeze", "gusty outflow winds", "calm and stagnant",
        ],
        "skies": [
            "hazy", "smoky skies", "bright sun", "partly sunny",
            "building cumulus", "sunny and hot", "clear and warm",
        ],
        "alerts": [
            "Excessive Heat Warning", "Heat Advisory", "Severe Thunderstorm Watch",
            "Flash Flood Warning", "Red Flag Warning", "Tornado Watch",
        ],
        "advice": [
            "stay hydrated", "wear sunscreen", "stay in the AC",
            "avoid strenuous outdoor work", "watch for rapidly rising water",
        ],
    },
}

# Hard-negative templates: weather words in non-weather contexts -> all 'O'
HARD_NEGATIVES = [
    "Let's take a rain check on dinner until next week.",
    "Fans are ready to storm the field if they win the championship.",
    "That is a really cool idea for the science project.",
    "She graduated with two degrees in biology and chemistry.",
    "Don't forget to wind up the grandfather clock before bed.",
    "He gave me a cold shoulder during the entire meeting.",
    "The team weathered the storm during the third quarter.",
    "Can you shed some light on how this algorithm works?",
    "I have a sunny disposition even on busy Mondays.",
    "Her presentation was a breeze compared to last month's review.",
    "We are snowed under with paperwork at the office right now.",
    "The negotiations hit a frosty patch yesterday afternoon.",
    "He was under the weather so he skipped band practice.",
    "Turn the oven up to 350 degrees for twenty minutes.",
    "The angle of the triangle measures exactly 45 degrees.",
    "Please hail a cab outside the main hotel entrance.",
    "They received a flurry of emails after the product launch.",
    "The boxer delivered a thunderous right hook in round four.",
    "My phone battery is freezing every time I open that app.",
    "She breezed through the final exam in under forty minutes.",
]

FILLERS_START = [
    "Hey,", "Yo,", "Quick question:", "Hey Siri,", "Excuse me,",
    "Good morning,", "Heads up:", "FYI,", "Look,", "Honestly,", "", "", "",
]

FILLERS_END = [
    "thanks!", "please", "let me know", "stay safe", "just checking",
    "any updates?", "what do you think?", "", "", "", "",
]


# ---------------------------------------------------------------------------
# 3. Structural Sentence Builders (Returning Token + BIO Tag Pairs)
# ---------------------------------------------------------------------------

def _tag_span(text: str, label: str) -> List[Tuple[str, str]]:
    """Tokenize a phrase and assign B-<label> / I-<label> tags."""
    toks = tokenize(text)
    if not toks:
        return []
    tagged = [(toks[0], f"B-{label}")]
    for t in toks[1:]:
        tagged.append((t, f"I-{label}"))
    return tagged


def _tag_outside(text: str) -> List[Tuple[str, str]]:
    """Tokenize outside text and assign 'O' tags."""
    return [(t, "O") for t in tokenize(text)]


def _apply_style_noise(
    tagged_tokens: List[Tuple[str, str]], rng: random.Random
) -> List[Tuple[str, str]]:
    """
    Apply realistic human text variations (lowercase, ALL CAPS, dropped apostrophes,
    missing trailing punctuation) while preserving exact token-label alignment.
    """
    style = rng.random()
    out: List[Tuple[str, str]] = []

    for tok, tag in tagged_tokens:
        new_tok = tok
        if style < 0.22:
            # Casual texting: all lowercase
            new_tok = new_tok.lower()
        elif style < 0.26:
            # Urgent alert / shouting: ALL CAPS
            new_tok = new_tok.upper()

        # Occasional dropped apostrophe in contractions (it's -> its, don't -> dont)
        if "'" in new_tok and rng.random() < 0.25:
            new_tok = new_tok.replace("'", "")

        out.append((new_tok, tag))

    # Occasionally drop trailing punctuation
    if out and out[-1][0] in {".", "?", "!"} and rng.random() < 0.30:
        out.pop()

    return out


def generate_sequence(rng: random.Random) -> List[Tuple[str, str]]:
    """Generate a single coherent, annotated token sequence."""
    # ~6% hard negatives so model learns lexical disambiguation
    if rng.random() < 0.06:
        sent = rng.choice(HARD_NEGATIVES)
        return _apply_style_noise(_tag_outside(sent), rng)

    regime_name = rng.choice(list(REGIMES.keys()))
    pool = REGIMES[regime_name]

    temp = rng.choice(pool["temps"])
    precip = rng.choice(pool["precips"])
    wind = rng.choice(pool["winds"])
    sky = rng.choice(pool["skies"])
    alert = rng.choice(pool["alerts"])
    advice = rng.choice(pool["advice"])
    loc = rng.choice(LOCATIONS)
    tm = rng.choice(TIMES)

    pattern = rng.randint(0, 15)
    seq: List[Tuple[str, str]] = []

    if pattern == 0:
        # Conversational precip + loc + time question
        prefix = rng.choice(FILLERS_START)
        if prefix:
            seq.extend(_tag_outside(prefix))
        seq.extend(_tag_outside(rng.choice(["is it gonna", "will it", "are we expecting", "any chance of"])))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_outside(rng.choice(["in", "around", "near"])))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("?"))

    elif pattern == 1:
        # Casual SMS with advice + temp + time
        seq.extend(_tag_outside(advice + ","))
        seq.extend(_tag_outside(rng.choice(["dropping to", "hitting", "staying", "temps around"])))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_span(tm, "TIME"))
        if rng.random() < 0.5:
            seq.extend(_tag_outside("with"))
            seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_outside("."))

    elif pattern == 2:
        # Formal NWS-style forecast
        seq.extend(_tag_outside("Expect"))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_outside("in"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside("with"))
        seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("."))

    elif pattern == 3:
        # Short fragmented search query
        frag = rng.randint(0, 3)
        if frag == 0:
            seq.extend(_tag_outside("7 day forecast for"))
            seq.extend(_tag_span(loc, "LOC"))
        elif frag == 1:
            seq.extend(_tag_outside("wind speed"))
            seq.extend(_tag_outside("in"))
            seq.extend(_tag_span(loc, "LOC"))
            seq.extend(_tag_span(tm, "TIME"))
        elif frag == 2:
            seq.extend(_tag_span(loc, "LOC"))
            seq.extend(_tag_outside("weather"))
            seq.extend(_tag_span(tm, "TIME"))
        else:
            seq.extend(_tag_outside("chance of"))
            seq.extend(_tag_span(precip, "PRECIP"))
            seq.extend(_tag_span(tm, "TIME"))

    elif pattern == 4:
        # NWS Alert bulletin
        seq.extend(_tag_span(alert, "ALERT"))
        seq.extend(_tag_outside("in effect for"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("due to"))
        if rng.random() < 0.6:
            seq.extend(_tag_span(precip, "PRECIP"))
        else:
            seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_outside("."))

    elif pattern == 5:
        # Temperature + Sky condition report
        seq.extend(_tag_outside("Currently"))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_outside("and"))
        seq.extend(_tag_span(sky, "SKY"))
        seq.extend(_tag_outside("in"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside("."))

    elif pattern == 6:
        # Multi-entity detailed forecast
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("in"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside(":"))
        seq.extend(_tag_span(sky, "SKY"))
        seq.extend(_tag_outside(", high near"))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_outside(","))
        seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_outside("."))

    elif pattern == 7:
        # User asking about temperature / attire
        seq.extend(_tag_outside("How cold is it" if regime_name in ("arctic_winter", "chilly_shoulder") else "How hot is it"))
        seq.extend(_tag_outside("in"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("? Should I"))
        seq.extend(_tag_outside(advice))
        seq.extend(_tag_outside("?"))

    elif pattern == 8:
        # Wind & Sky aviation/marine style report
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside("reporting"))
        seq.extend(_tag_span(sky, "SKY"))
        seq.extend(_tag_outside("with"))
        seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("."))

    elif pattern == 9:
        # Alert + Actionable advice
        seq.extend(_tag_outside("The NWS issued a"))
        seq.extend(_tag_span(alert, "ALERT"))
        seq.extend(_tag_outside("for"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside("—"))
        seq.extend(_tag_outside(advice))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("!"))

    elif pattern == 10:
        # Transition forecast (sky -> precip)
        seq.extend(_tag_span(sky, "SKY"))
        seq.extend(_tag_outside("early, changing to"))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("with temps around"))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_outside("."))

    elif pattern == 11:
        # Direct question about wind or sky
        seq.extend(_tag_outside("Will it be"))
        seq.extend(_tag_span(sky, "SKY"))
        seq.extend(_tag_outside("or"))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("near"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_outside("?"))

    elif pattern == 12:
        # Conversational chat about current weather
        seq.extend(_tag_outside("Man, it is"))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_outside("and"))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_outside("outside"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("!"))

    elif pattern == 13:
        # Commute / travel check
        seq.extend(_tag_outside("Checking road conditions for"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("— seeing"))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_outside("and"))
        seq.extend(_tag_span(wind, "WIND"))
        seq.extend(_tag_outside("."))

    elif pattern == 14:
        # Alert query
        seq.extend(_tag_outside("Is there a"))
        seq.extend(_tag_span(alert, "ALERT"))
        seq.extend(_tag_outside("active for"))
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside("?"))

    else:
        # Compact summary
        seq.extend(_tag_span(loc, "LOC"))
        seq.extend(_tag_span(tm, "TIME"))
        seq.extend(_tag_outside(":"))
        seq.extend(_tag_span(temp, "TEMP"))
        seq.extend(_tag_outside(","))
        seq.extend(_tag_span(precip, "PRECIP"))
        seq.extend(_tag_outside(","))
        seq.extend(_tag_span(sky, "SKY"))
        suffix = rng.choice(FILLERS_END)
        if suffix:
            seq.extend(_tag_outside(suffix))

    return _apply_style_noise(seq, rng)


# ---------------------------------------------------------------------------
# 4. High-Speed CRFsuite Token Feature Extractor
# ---------------------------------------------------------------------------

def extract_sequence_lines(tagged_tokens: List[Tuple[str, str]]) -> List[str]:
    """
    Extract rich CRFsuite feature lines for an entire token sequence.
    Precomputes per-token attributes once so context windows are O(1) lookups.
    """
    n = len(tagged_tokens)
    if n == 0:
        return []

    words = [t[0] for t in tagged_tokens]
    labels = [t[1] for t in tagged_tokens]

    lowers = [w.lower() for w in words]
    esc_words = [escape_crfsuite(w) for w in words]
    esc_lowers = [escape_crfsuite(lw) for lw in lowers]
    shapes = [escape_crfsuite(get_word_shape(w)) for w in words]

    lines: List[str] = []

    for i in range(n):
        w = words[i]
        lw = lowers[i]
        ew = esc_words[i]
        elw = esc_lowers[i]
        sh = shapes[i]

        feats = [
            labels[i],
            "bias",
            f"w[0]={elw}",
            f"w_exact[0]={ew}",
            f"shape[0]={sh}",
        ]

        # Prefixes and suffixes
        w_len = len(elw)
        if w_len >= 2:
            feats.append(f"pref2={elw[:2]}")
            feats.append(f"suf2={elw[-2:]}")
        if w_len >= 3:
            feats.append(f"pref3={elw[:3]}")
            feats.append(f"suf3={elw[-3:]}")

        # Orthographic / character flags
        if w.isdigit():
            feats.append("is_digit=1")
        if DIGIT_RE.search(w):
            feats.append("has_digit=1")
        if w.istitle():
            feats.append("is_title=1")
        if w.isupper() and len(w) > 1:
            feats.append("is_upper=1")
        if w in PUNCT_SET or (len(w) == 1 and not w.isalnum()):
            feats.append("is_punct=1")

        # Domain gazetteer flags
        if lw in UNITS:
            feats.append("is_unit=1")
        if lw in TIME_WORDS:
            feats.append("is_time_word=1")
        if lw in DIRECTIONS:
            feats.append("is_direction=1")

        # Sequence boundaries & context windows (-2, -1, +1, +2)
        if i == 0:
            feats.append("BOS")
        if i == n - 1:
            feats.append("EOS")

        if i >= 1:
            feats.append(f"w[-1]={esc_lowers[i - 1]}")
            feats.append(f"shape[-1]={shapes[i - 1]}")
            feats.append(f"w[-1]+w[0]={esc_lowers[i - 1]}_{elw}")
        if i >= 2:
            feats.append(f"w[-2]={esc_lowers[i - 2]}")
            feats.append(f"shape[-2]={shapes[i - 2]}")

        if i + 1 < n:
            feats.append(f"w[+1]={esc_lowers[i + 1]}")
            feats.append(f"shape[+1]={shapes[i + 1]}")
            feats.append(f"w[0]+w[+1]={elw}_{esc_lowers[i + 1]}")
        if i + 2 < n:
            feats.append(f"w[+2]={esc_lowers[i + 2]}")
            feats.append(f"shape[+2]={shapes[i + 2]}")

        lines.append("\t".join(feats))

    return lines


# ---------------------------------------------------------------------------
# 5. Streaming Main Loop & Verification Preview
# ---------------------------------------------------------------------------

def generate_dataset(
    output_path: str,
    num_sequences: int = 25_000,
    seed: int = 42,
    progress_interval: int = 1_000,
) -> None:
    rng = random.Random(seed)
    start_time = time.perf_counter()

    print(f"Generating {num_sequences:,} sequences -> '{output_path}'...\n")

    # Large write buffer (8 MB) maximizes sequential disk throughput with near-zero RAM
    with open(output_path, "w", encoding="utf-8", buffering=8 * 1024 * 1024) as f:
        write = f.write
        for idx in range(1, num_sequences + 1):
            seq = generate_sequence(rng)
            lines = extract_sequence_lines(seq)
            if lines:
                write("\n".join(lines))
                write("\n\n")

            if idx % progress_interval == 0:
                elapsed = time.perf_counter() - start_time
                rate = idx / elapsed
                sample_text = " ".join(tok for tok, _ in seq)
                print(
                    f"[{idx:>7,} / {num_sequences:,} | {elapsed:5.1f}s | {rate:,.0f}/s] "
                    f"{sample_text}"
                )

    total_time = time.perf_counter() - start_time
    size_mb = os.path.getsize(output_path) / (1024 * 1024)
    print(
        f"\nDone! Wrote {num_sequences:,} sequences ({size_mb:.1f} MB) "
        f"in {total_time:.2f}s."
    )


def print_preview(output_path: str, num_lines: int = 20) -> None:
    print(f"\n--- Preview (first {num_lines} lines of {output_path}) ---")
    with open(output_path, "r", encoding="utf-8") as f:
        for i in range(num_lines):
            line = f.readline()
            if not line:
                break
            print(f"{i + 1:02d}: {line.rstrip(chr(10))}")
    print("--- End Preview ---")


def main() -> None:
    parser = argparse.ArgumentParser(
        description="Generate synthetic weather NER dataset in CRFsuite CLI format."
    )
    parser.add_argument(
        "-o",
        "--output",
        default="weather_train.txt",
        help="Output file path (default: weather_train.txt)",
    )
    parser.add_argument(
        "-n",
        "--num-sequences",
        type=int,
        default=25_000,
        help="Number of sentences/sequences to generate (default: 25000)",
    )
    parser.add_argument(
        "--seed",
        type=int,
        default=42,
        help="Random seed for reproducibility (default: 42)",
    )
    args = parser.parse_args()

    generate_dataset(
        output_path=args.output,
        num_sequences=args.num_sequences,
        seed=args.seed,
        progress_interval=1_000,
    )
    print_preview(args.output, num_lines=20)


if __name__ == "__main__":
    main()

