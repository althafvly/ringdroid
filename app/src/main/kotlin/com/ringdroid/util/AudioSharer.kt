package com.ringdroid.util

import android.app.Activity
import android.content.ClipData
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import com.ringdroid.activity.RingdroidSelectActivity

/** Opens the system share sheet for an audio file, granting the receiver read access. */
internal fun shareAudio(activity: Activity, uri: Uri) {
    val resolver = activity.contentResolver
    val send =
        Intent(Intent.ACTION_SEND)
            .setType(resolver.getType(uri) ?: "audio/*")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newUri(resolver, null, uri)
    val chooser =
        Intent
            .createChooser(send, null)
            .putExtra(
                Intent.EXTRA_EXCLUDE_COMPONENTS,
                arrayOf(ComponentName(activity, RingdroidSelectActivity::class.java)),
            )
    activity.startActivity(chooser)
}
