package com.tzionx.voice.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TzionUiHelpersTest {

    @Test
    fun parseSizeBytes_parsesUnitsAccurately() {
        assertEquals(512L, TzionFormatters.parseSizeBytes("512 B"))
        assertEquals(1024L, TzionFormatters.parseSizeBytes("1 KB"))
        assertEquals(2L * 1024L * 1024L, TzionFormatters.parseSizeBytes("2.0 MB"))
        assertEquals(0L, TzionFormatters.parseSizeBytes("unknown"))
    }

    @Test
    fun formatBytes_scalesCleanly() {
        assertEquals("0 KB", TzionFormatters.formatBytes(0L))
        assertEquals("1 KB", TzionFormatters.formatBytes(500L))
        assertEquals("2.5 MB", TzionFormatters.formatBytes((2.5 * 1024 * 1024).toLong()))
    }

    @Test
    fun formatSeconds_formatsMinutesAndSeconds() {
        assertEquals("15 seconds", TzionFormatters.formatSeconds(15))
        assertEquals("1 minute", TzionFormatters.formatSeconds(60))
        assertEquals("2 minutes", TzionFormatters.formatSeconds(120))
        assertEquals("90 seconds", TzionFormatters.formatSeconds(90))
    }

    @Test
    fun defaultGreetingScript_matchesCanonicalText() {
        assertTrue(
            DEFAULT_GREETING_SCRIPT.contains("Hello, you have reached this number."),
        )
        assertTrue(
            DEFAULT_GREETING_SCRIPT.endsWith("Please leave your message after the beep."),
        )
    }
}
