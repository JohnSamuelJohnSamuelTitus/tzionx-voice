package com.tzionx.voice.ui

import java.util.Locale

/** Canonical default greeting text required for TzionX Voice. */
const val DEFAULT_GREETING_SCRIPT =
    "Hello, you have reached this number. I am unable to answer your call right now. Please leave your message after the beep."

/** Pure offline size and duration formatters shared by UI and JVM unit tests. */
object TzionFormatters {

    fun parseSizeBytes(sizeLabel: String): Long {
        val trimmed = sizeLabel.trim()
        val parts = trimmed.split(" ")
        if (parts.size < 2) return 0L
        val value = parts[0].toDoubleOrNull() ?: return 0L
        return when (parts[1].uppercase(Locale.ROOT)) {
            "B" -> value.toLong()
            "KB" -> (value * 1024.0).toLong()
            "MB" -> (value * 1024.0 * 1024.0).toLong()
            "GB" -> (value * 1024.0 * 1024.0 * 1024.0).toLong()
            else -> 0L
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        }
    }

    fun formatSeconds(s: Int): String = when {
        s < 60 -> "$s seconds"
        s == 60 -> "1 minute"
        s % 60 == 0 -> "${s / 60} minutes"
        else -> "$s seconds"
    }
}
