package com.ringdroid.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioSearchTest {
    private val row = listOf("alpha_tone", "Ünïcode Привет", null)

    @Test
    fun matchesAnyColumnIgnoringCase() {
        assertTrue(AudioSearch.matches("ALPHA", row))
        assertTrue(AudioSearch.matches("ünÏ", row))
        assertTrue(AudioSearch.matches("привет", row))
    }

    @Test
    fun specialCharactersMatchLiterally() {
        assertTrue(AudioSearch.matches("_", row))
        assertFalse(AudioSearch.matches("%", row))
        assertFalse(AudioSearch.matches("\\", row))
        assertFalse(AudioSearch.matches("a%e", row))
    }

    @Test
    fun noMatchWhenAllColumnsAreNull() {
        assertFalse(AudioSearch.matches("a", listOf(null, null, null)))
    }
}
