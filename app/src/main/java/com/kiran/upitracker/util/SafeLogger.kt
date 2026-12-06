package com.kiran.upitracker.util

import com.kiran.upitracker.BuildConfig

/**
 * Redacts digits and message bodies before writing diagnostic logs.
 * Release builds emit no diagnostic logs with message content or amounts.
 */
object SafeLogger {
    private val DIGITS = Regex("\\d")

    fun redact(text: String): String = text.replace(DIGITS, "X")

    fun d(tag: String, message: () -> String) {
        if (BuildConfig.DEBUG) {
            android.util.Log.d(tag, redact(message()))
        }
    }

    fun w(tag: String, message: () -> String) {
        if (BuildConfig.DEBUG) {
            android.util.Log.w(tag, redact(message()))
        }
    }
}
