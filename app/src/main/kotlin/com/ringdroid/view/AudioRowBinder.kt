package com.ringdroid.view

import android.content.res.ColorStateList
import android.database.Cursor
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.SimpleCursorAdapter
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.ringdroid.R
import com.ringdroid.data.AudioRow.Companion.isFlagSet
import com.ringdroid.soundfile.SoundFile

/** Binds a list row: the kind icon, optional artist and album, and the options button. */
internal class AudioRowBinder(private val onOptions: (anchor: View, position: Int) -> Unit) :
    SimpleCursorAdapter.ViewBinder {
    override fun setViewValue(view: View, cursor: Cursor, columnIndex: Int): Boolean {
        when (view.id) {
            R.id.row_options_button -> {
                val position = cursor.position
                view.setOnClickListener { onOptions(it, position) }
                val title = cursor.getString(
                    cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE),
                )
                view.contentDescription =
                    view.context.getString(R.string.button_options) + ", " + title.orEmpty()
            }

            R.id.row_icon -> {
                setSoundIcon(view as ImageView, cursor)
            }

            R.id.row_artist -> {
                bindOptionalText(view as TextView, cursor.getString(columnIndex), hideZero = false)
            }

            R.id.row_album -> {
                bindOptionalText(view as TextView, cursor.getString(columnIndex), hideZero = true)
            }

            else -> {
                return false
            }
        }
        return true
    }

    // MediaStore reports missing tags as "<unknown>" (and a missing album as "0").
    private fun bindOptionalText(view: TextView, text: String?, hideZero: Boolean) {
        val hidden =
            text.isNullOrEmpty() || text.equals("<unknown>", ignoreCase = true) ||
                (hideZero && text == "0")
        view.isVisible = !hidden
        if (!hidden) {
            view.text = text
        }
    }

    private fun setSoundIcon(view: ImageView, cursor: Cursor) {
        val kind =
            when {
                cursor.isFlagSet(MediaStore.Audio.Media.IS_RINGTONE) -> {
                    SoundKind(
                        R.drawable.baseline_call_24,
                        R.color.category_icon_ringtone,
                        R.color.category_container_ringtone,
                        R.string.type_ringtone,
                    )
                }

                cursor.isFlagSet(MediaStore.Audio.Media.IS_ALARM) -> {
                    SoundKind(
                        R.drawable.baseline_access_alarm_24,
                        R.color.category_icon_alarm,
                        R.color.category_container_alarm,
                        R.string.type_alarm,
                    )
                }

                cursor.isFlagSet(MediaStore.Audio.Media.IS_NOTIFICATION) -> {
                    SoundKind(
                        R.drawable.baseline_notifications_24,
                        R.color.category_icon_notification,
                        R.color.category_container_notification,
                        R.string.type_notification,
                    )
                }

                else -> {
                    SoundKind(
                        R.drawable.baseline_music_note_24,
                        R.color.category_icon_music,
                        R.color.category_container_music,
                        R.string.type_music,
                    )
                }
            }
        val filename = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
        val supported = filename != null && SoundFile.isFilenameSupported(filename)
        val context = view.context
        view.setImageResource(kind.icon)
        view.contentDescription = context.getText(kind.label)
        view.imageTintList =
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    context,
                    if (supported) kind.iconColor else R.color.category_icon_unsupported,
                ),
            )
        view.backgroundTintList =
            ColorStateList.valueOf(
                ContextCompat.getColor(
                    context,
                    if (supported) kind.containerColor else R.color.category_container_unsupported,
                ),
            )
    }

    private class SoundKind(
        @DrawableRes val icon: Int,
        @ColorRes val iconColor: Int,
        @ColorRes val containerColor: Int,
        @StringRes val label: Int,
    )
}
