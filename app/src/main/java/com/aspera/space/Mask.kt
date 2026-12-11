package com.aspera.space

import android.content.Context
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import android.os.SystemClock

object Mask {
    init {
        try {
            System.loadLibrary("aspera_native")
        } catch (e: UnsatisfiedLinkError) {
            Log.e("Mask", "Failed to load aspera_native library.", e)
        }
    }

    private external fun Ignite(modelPath: String): Boolean
    private external fun Purge()
    private external fun Resolve(query: String): String

    private var modelFilePath: String? = null

    // Exact tokenizer regex matching Python Training_File_Creator.py and C++ Mask.cpp
    private val TOKEN_RE = Regex(
        """\d{1,2}:\d{2}(?:\s*[ap]\.?m\.?)?|-?\d+(?:\.\d+)?°[FCfc]?|-?\d+(?:\.\d+)?%|\d+(?:\.\d+)?-\d+(?:\.\d+)?|-?\d+(?:,\d{3})*(?:\.\d+)?|[A-Za-z]+(?:['’][A-Za-z]+)+|[A-Za-z]+|[^\sA-Za-z0-9]"""
    )

    fun tokenize(text: String): List<String> {
        return TOKEN_RE.findAll(text).map { it.value }.toList()
    }

    fun setup(context: Context, modelFileName: String = "weather_AsperaInt.model") {
        val start = SystemClock.elapsedRealtimeNanos()
        try {
            val file = File(context.filesDir, modelFileName)
            if (!file.exists()) {
                context.assets.open(modelFileName).use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                Log.d("MaskTiming", "CRF Model extracted in ${(SystemClock.elapsedRealtimeNanos() - start) / 1_000_000} ms.")
            }
            modelFilePath = file.absolutePath
            Ignite(file.absolutePath)
        } catch (e: Exception) {
            Log.e("Mask", "Setup failed", e)
        }
    }

    fun processQuery(input: String): String {
        val path = modelFilePath ?: return "UNKNOWN"

        val igniteSuccess = Ignite(path)
        if (!igniteSuccess) {
            Log.e("Mask", "Failed to ignite CRF model")
            return "IGNITE_FAILED"
        }

        val start = SystemClock.elapsedRealtimeNanos()
        val result = Resolve(input)
        Log.d("MaskTiming", "CRF Resolve: ${(SystemClock.elapsedRealtimeNanos() - start) / 1_000_000} ms")

        println(result)
        return result
    }
}
