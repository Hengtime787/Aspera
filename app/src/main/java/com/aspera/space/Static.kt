package com.aspera.space

import android.content.Context


data class MaskFinal(
    val tokens: List<String>,
    val labels: List<String>
)

// Named after 65daysofstatic, and their awesome soundtrack for No Man's Sky. //
fun Context.Mask(): MaskFinal {
    val insaneintherainSnap = insaneintherain
    // added a Snap for a quick snapshot so it deosn't like hitch there if it's read twice and somehow changes.
    val tokens = Mask.tokenize(insaneintherainSnap)
    val resolution = Mask.processQuery(insaneintherainSnap)
    val labels = resolution.split("\\s+".toRegex())
    // this parts quite useful and just modular

    return MaskFinal(tokens, labels)

}


// purpose : argument engine. the regular arg_engine.kt name would suck tho. ///////////



