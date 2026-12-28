package com.ringdroid.data

import android.database.Cursor
import android.database.MatrixCursor
import android.provider.MediaStore

internal object AudioSearch {
    private val COLUMNS =
        arrayOf(
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
        )

    fun matches(text: String, values: List<String?>): Boolean =
        values.any { it?.contains(text, ignoreCase = true) == true }

    fun filter(cursor: Cursor, text: String): Cursor = cursor.use { source ->
        val searched = COLUMNS.map { source.getColumnIndexOrThrow(it) }
        val result = MatrixCursor(source.columnNames)
        while (source.moveToNext()) {
            if (matches(text, searched.map { source.getString(it) })) {
                result.addRow(Array(source.columnCount) { value(source, it) })
            }
        }
        result
    }

    private fun value(cursor: Cursor, column: Int): Any? = when (cursor.getType(column)) {
        Cursor.FIELD_TYPE_NULL -> null
        Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(column)
        Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(column)
        Cursor.FIELD_TYPE_BLOB -> cursor.getBlob(column)
        else -> cursor.getString(column)
    }
}
