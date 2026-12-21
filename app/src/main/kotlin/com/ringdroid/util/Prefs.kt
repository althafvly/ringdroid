package com.ringdroid.util

import android.content.Context
import android.content.SharedPreferences

/** The app's single preferences file; prefix keys with the screen or feature that owns them. */
object Prefs {
    private const val NAME = "ringdroid"

    fun get(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)
}
