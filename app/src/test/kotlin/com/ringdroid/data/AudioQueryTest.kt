package com.ringdroid.data

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class AudioQueryTest {
    private val extensions = arrayOf("mp3", "wav")
    private val roots = listOf("/sdcard", "/storage/1234")

    @Test
    fun supportedFilesOnStorageRoots() {
        val query = AudioQuery.build(false, extensions, roots)
        assertEquals(
            "((_DATA LIKE ?) OR (_DATA LIKE ?)) AND (_DATA LIKE ? OR _DATA LIKE ?)",
            query.selection,
        )
        assertArrayEquals(
            arrayOf("%.mp3", "%.wav", "/sdcard/%", "/storage/1234/%"),
            query.selectionArgs,
        )
    }

    @Test
    fun showAllMatchesEverything() {
        val query = AudioQuery.build(true, extensions, roots)
        assertEquals("(_DATA LIKE ?)", query.selection)
        assertArrayEquals(arrayOf("%"), query.selectionArgs)
    }

    @Test
    fun sortsByTitleByDefault() {
        assertEquals("title ASC", AudioQuery.build(true, extensions, roots).sortOrder)
    }

    @Test
    fun sortOrderFollowsChoice() {
        assertEquals(
            "artist ASC, title ASC",
            AudioQuery.build(true, extensions, roots, AudioSort.ARTIST).sortOrder,
        )
        assertEquals(
            "date_added DESC",
            AudioQuery.build(true, extensions, roots, AudioSort.DATE_ADDED).sortOrder,
        )
    }
}
