package com.ringdroid.dialog

import android.view.LayoutInflater
import android.view.View
import androidx.annotation.StringRes
import androidx.core.view.isInvisible
import com.ringdroid.R
import com.ringdroid.data.AudioSort
import com.ringdroid.databinding.SelectSortPopupBinding
import com.ringdroid.databinding.SelectSortRowBinding

/** Lists the audio sort orders, with a check on the current one. */
internal object SortPopup {
    private const val WIDTH_DP = 240
    private const val Y_OFFSET_DP = 8

    fun show(anchor: View, current: AudioSort, onSelected: (AudioSort) -> Unit) {
        val inflater = LayoutInflater.from(anchor.context)
        val binding = SelectSortPopupBinding.inflate(inflater)
        val popup = Popups.create(binding.root, WIDTH_DP)
        for (sort in AudioSort.entries) {
            val row = SelectSortRowBinding.inflate(inflater, binding.root, true)
            row.sortLabel.setText(labelOf(sort))
            row.sortCheck.isInvisible = sort != current
            row.root.isSelected = sort == current
            row.root.setOnClickListener {
                popup.dismiss()
                if (sort != current) {
                    onSelected(sort)
                }
            }
        }
        Popups.showAlignedRight(popup, anchor, WIDTH_DP, Y_OFFSET_DP)
    }

    @StringRes
    fun labelOf(sort: AudioSort): Int = when (sort) {
        AudioSort.TITLE -> R.string.sort_title
        AudioSort.ARTIST -> R.string.sort_artist
        AudioSort.ALBUM -> R.string.sort_album
        AudioSort.DATE_ADDED -> R.string.sort_date_added
        AudioSort.DURATION -> R.string.sort_duration
    }
}
