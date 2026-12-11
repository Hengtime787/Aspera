// Created by Matthew* on 11/13/26.
// Updated with exact CRFsuite tokenizer and feature extraction parity for weather_AsperaInt.model.

#include <jni.h>
#include <string>
#include <vector>
#include <memory>
#include <mutex>
#include <sstream>
#include <regex>
#include <unordered_set>
#include <cctype>
#include <algorithm>
#include <android/log.h>
#include "crfsuite.hpp"

#define TAG "MaskJNI"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

static std::unique_ptr<CRFSuite::Tagger> g_tagger = nullptr;
static std::mutex g_crf_mutex;

// Exact tokenizer regex matching Python Training_File_Creator.py
const std::regex TOKEN_RE(
    "\\d{1,2}:\\d{2}(?:\\s*[ap]\\.?m\\.?)?"
    "|-?\\d+(?:\\.\\d+)?°[FCfc]?"
    "|-?\\d+(?:\\.\\d+)?%"
    "|\\d+(?:\\.\\d+)?-\\d+(?:\\.\\d+)?"
    "|-?\\d+(?:,\\d{3})*(?:\\.\\d+)?"
    "|[A-Za-z]+(?:['’][A-Za-z]+)+"
    "|[A-Za-z]+"
    "|[^\\sA-Za-z0-9]"
);

// Domain Gazetteers matching Training_File_Creator.py
const std::unordered_set<std::string> UNITS = {
    "mph", "knots", "knot", "kts", "km/h", "kph", "m/s",
    "degrees", "degree", "deg", "f", "c", "°f", "°c", "°",
    "inches", "inch", "in", "feet", "foot", "ft", "cm", "mm",
    "%", "percent", "mb", "hpa", "inhg"
};

const std::unordered_set<std::string> TIME_WORDS = {
    "today", "tonight", "tomorrow", "yesterday", "now", "currently",
    "morning", "afternoon", "evening", "night", "overnight", "midday", "noon", "midnight",
    "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
    "mon", "tue", "wed", "thu", "fri", "sat", "sun",
    "weekend", "week", "day", "days", "hour", "hours", "am", "pm",
    "early", "late", "dawn", "dusk", "sunrise", "sunset"
};

const std::unordered_set<std::string> DIRECTIONS = {
    "n", "s", "e", "w", "ne", "nw", "se", "sw",
    "nne", "nnw", "sse", "ssw", "ene", "ese", "wnw", "wsw",
    "north", "south", "east", "west",
    "northeast", "northwest", "southeast", "southwest",
    "northern", "southern", "eastern", "western",
    "northeasterly", "northwesterly", "southeasterly", "southwesterly",
    "onshore", "offshore", "upslope", "downslope"
};

const std::unordered_set<std::string> PUNCT_SET = {
    ".", ",", "!", "?", ";", ":", "'", "\"", "(", ")", "[", "]", "{", "}",
    "–", "—", "-", "/", "\\", "@", "#", "$", "%", "^", "&", "*", "+", "=",
    "~", "`", "|", "<", ">"
};

std::vector<std::string> tokenize(const std::string& text) {
    std::vector<std::string> tokens;
    auto begin = std::sregex_iterator(text.begin(), text.end(), TOKEN_RE);
    auto end = std::sregex_iterator();
    for (auto it = begin; it != end; ++it) {
        tokens.push_back(it->str());
    }
    return tokens;
}

std::string to_lower_str(const std::string& s) {
    std::string out = s;
    for (char& c : out) {
        c = std::tolower(static_cast<unsigned char>(c));
    }
    return out;
}

std::string get_word_shape(const std::string& token) {
    std::string chars = "";
    std::string prev = "";
    for (size_t i = 0; i < token.length(); ++i) {
        unsigned char ch = token[i];
        std::string c;
        if (ch >= 'A' && ch <= 'Z') {
            c = "X";
        } else if (ch >= 'a' && ch <= 'z') {
            c = "x";
        } else if (ch >= '0' && ch <= '9') {
            c = "d";
        } else {
            c = std::string(1, ch);
        }
        if (c != prev || (c != "X" && c != "x" && c != "d")) {
            chars += c;
            prev = c;
        }
    }
    return chars;
}

bool is_all_digits(const std::string& s) {
    if (s.empty()) return false;
    for (char c : s) {
        if (!std::isdigit(static_cast<unsigned char>(c))) return false;
    }
    return true;
}

bool has_digit(const std::string& s) {
    for (char c : s) {
        if (std::isdigit(static_cast<unsigned char>(c))) return true;
    }
    return false;
}

bool is_title(const std::string& s) {
    if (s.empty()) return false;
    if (!std::isupper(static_cast<unsigned char>(s[0]))) return false;
    for (size_t i = 1; i < s.length(); ++i) {
        if (std::isupper(static_cast<unsigned char>(s[i]))) return false;
    }
    return true;
}

bool is_upper(const std::string& s) {
    if (s.length() <= 1) return false;
    bool has_alpha = false;
    for (char c : s) {
        if (std::isalpha(static_cast<unsigned char>(c))) {
            has_alpha = true;
            if (!std::isupper(static_cast<unsigned char>(c))) return false;
        }
    }
    return has_alpha;
}

bool is_punct(const std::string& s) {
    if (PUNCT_SET.find(s) != PUNCT_SET.end()) return true;
    if (s.length() == 1) {
        unsigned char c = s[0];
        if (!std::isalnum(c) && !std::isspace(c)) return true;
    }
    return false;
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_aspera_space_Mask_Ignite(
        JNIEnv* env,
        jobject thiz,
        jstring modelPath_) {

    std::lock_guard<std::mutex> lock(g_crf_mutex);

    if (g_tagger != nullptr) {
        return JNI_TRUE;
    }

    const char* modelPath = env->GetStringUTFChars(modelPath_, nullptr);
    if (modelPath == nullptr) {
        LOGE("Failed to get CRF model path string.");
        return JNI_FALSE;
    }

    try {
        auto tagger = std::make_unique<CRFSuite::Tagger>();
        if (!tagger->open(modelPath)) {
            LOGE("Failed to open CRF model at: %s", modelPath);
            env->ReleaseStringUTFChars(modelPath_, modelPath);
            return JNI_FALSE;
        }
        g_tagger = std::move(tagger);
        env->ReleaseStringUTFChars(modelPath_, modelPath);
        LOGD("CRFsuite model successfully ignited.");
        return JNI_TRUE;
    } catch (const std::exception& e) {
        LOGE("Exception igniting CRFsuite model: %s", e.what());
        env->ReleaseStringUTFChars(modelPath_, modelPath);
        return JNI_FALSE;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_aspera_space_Mask_Purge(
        JNIEnv* env,
        jobject thiz) {
    std::lock_guard<std::mutex> lock(g_crf_mutex);
    g_tagger.reset();
    LOGD("CRFsuite model purged, RAM freed.");
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_aspera_space_Mask_Resolve(
        JNIEnv* env,
        jobject thiz,
        jstring query_) {
    std::lock_guard<std::mutex> lock(g_crf_mutex);

    if (g_tagger == nullptr) {
        LOGE("CRFsuite model not ignited!");
        return env->NewStringUTF("UNKNOWN");
    }

    const char* query = env->GetStringUTFChars(query_, nullptr);
    if (query == nullptr) {
        return env->NewStringUTF("UNKNOWN");
    }

    std::string text(query);
    env->ReleaseStringUTFChars(query_, query);

    try {
        std::vector<std::string> tokens = tokenize(text);
        if (tokens.empty()) {
            return env->NewStringUTF("EMPTY_SEQUENCE");
        }

        int n = tokens.size();
        std::vector<std::string> lowers(n);
        std::vector<std::string> shapes(n);
        for (int i = 0; i < n; ++i) {
            lowers[i] = to_lower_str(tokens[i]);
            shapes[i] = get_word_shape(tokens[i]);
        }

        CRFSuite::ItemSequence xseq;
        for (int i = 0; i < n; ++i) {
            const std::string& w = tokens[i];
            const std::string& lw = lowers[i];
            const std::string& sh = shapes[i];

            CRFSuite::Item item;
            item.push_back(CRFSuite::Attribute("bias", 1.0));
            item.push_back(CRFSuite::Attribute("w[0]=" + lw, 1.0));
            item.push_back(CRFSuite::Attribute("w_exact[0]=" + w, 1.0));
            item.push_back(CRFSuite::Attribute("shape[0]=" + sh, 1.0));

            // Prefixes and suffixes
            size_t w_len = lw.length();
            if (w_len >= 2) {
                item.push_back(CRFSuite::Attribute("pref2=" + lw.substr(0, 2), 1.0));
                item.push_back(CRFSuite::Attribute("suf2=" + lw.substr(w_len - 2), 1.0));
            }
            if (w_len >= 3) {
                item.push_back(CRFSuite::Attribute("pref3=" + lw.substr(0, 3), 1.0));
                item.push_back(CRFSuite::Attribute("suf3=" + lw.substr(w_len - 3), 1.0));
            }

            // Orthographic / character flags
            if (is_all_digits(w)) {
                item.push_back(CRFSuite::Attribute("is_digit=1", 1.0));
            }
            if (has_digit(w)) {
                item.push_back(CRFSuite::Attribute("has_digit=1", 1.0));
            }
            if (is_title(w)) {
                item.push_back(CRFSuite::Attribute("is_title=1", 1.0));
            }
            if (is_upper(w)) {
                item.push_back(CRFSuite::Attribute("is_upper=1", 1.0));
            }
            if (is_punct(w)) {
                item.push_back(CRFSuite::Attribute("is_punct=1", 1.0));
            }

            // Domain gazetteer flags
            if (UNITS.find(lw) != UNITS.end()) {
                item.push_back(CRFSuite::Attribute("is_unit=1", 1.0));
            }
            if (TIME_WORDS.find(lw) != TIME_WORDS.end()) {
                item.push_back(CRFSuite::Attribute("is_time_word=1", 1.0));
            }
            if (DIRECTIONS.find(lw) != DIRECTIONS.end()) {
                item.push_back(CRFSuite::Attribute("is_direction=1", 1.0));
            }

            // Sequence boundaries
            if (i == 0) {
                item.push_back(CRFSuite::Attribute("BOS", 1.0));
            }
            if (i == n - 1) {
                item.push_back(CRFSuite::Attribute("EOS", 1.0));
            }

            // Context window features (-2, -1, +1, +2)
            if (i >= 1) {
                item.push_back(CRFSuite::Attribute("w[-1]=" + lowers[i - 1], 1.0));
                item.push_back(CRFSuite::Attribute("shape[-1]=" + shapes[i - 1], 1.0));
                item.push_back(CRFSuite::Attribute("w[-1]+w[0]=" + lowers[i - 1] + "_" + lw, 1.0));
            }
            if (i >= 2) {
                item.push_back(CRFSuite::Attribute("w[-2]=" + lowers[i - 2], 1.0));
                item.push_back(CRFSuite::Attribute("shape[-2]=" + shapes[i - 2], 1.0));
            }
            if (i + 1 < n) {
                item.push_back(CRFSuite::Attribute("w[+1]=" + lowers[i + 1], 1.0));
                item.push_back(CRFSuite::Attribute("shape[+1]=" + shapes[i + 1], 1.0));
                item.push_back(CRFSuite::Attribute("w[0]+w[+1]=" + lw + "_" + lowers[i + 1], 1.0));
            }
            if (i + 2 < n) {
                item.push_back(CRFSuite::Attribute("w[+2]=" + lowers[i + 2], 1.0));
                item.push_back(CRFSuite::Attribute("shape[+2]=" + shapes[i + 2], 1.0));
            }

            xseq.push_back(item);
        }

        CRFSuite::StringList labels = g_tagger->tag(xseq);
        if (labels.empty()) {
            return env->NewStringUTF("UNKNOWN");
        }

        std::string result;
        for (size_t i = 0; i < labels.size(); ++i) {
            if (i > 0) result += ' ';
            result += labels[i];
        }

        return env->NewStringUTF(result.c_str());
    } catch (const std::exception& e) {
        LOGE("CRF Prediction exception: %s", e.what());
        return env->NewStringUTF("ERROR: EXCEPTION");
    }
}
