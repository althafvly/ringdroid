package com.ringdroid.data

import android.provider.MediaStore.Audio.Media

/** Orders for the audio list; artist and album orders break ties by title. */
internal enum class AudioSort(val orderBy: String) {
    TITLE("${Media.TITLE} ASC"),
    ARTIST("${Media.ARTIST} ASC, ${Media.TITLE} ASC"),
    ALBUM("${Media.ALBUM} ASC, ${Media.TITLE} ASC"),
    DATE_ADDED("${Media.DATE_ADDED} DESC"),
    DURATION("${Media.DURATION} ASC"),
}
