package com.ringdroid.dialog

import android.view.LayoutInflater
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Switch
import com.ringdroid.BuildConfig
import com.ringdroid.R
import com.ringdroid.data.AudioSort
import com.ringdroid.databinding.SelectOptionsPopupBinding

/** The select screen's overflow menu: the "show all audio" switch, sorting and the about dialog. */
internal object OptionsPopup {
    private const val WIDTH_DP = 280
    private const val Y_OFFSET_DP = 8

    fun show(
        anchor: View,
        showAll: Boolean,
        sort: AudioSort,
        onShowAllChanged: (Boolean) -> Unit,
        onSortChanged: (AudioSort) -> Unit,
    ) {
        val context = anchor.context
        val binding = SelectOptionsPopupBinding.inflate(LayoutInflater.from(context))
        var checked = showAll
        binding.switchShowAll.isChecked = checked
        binding.menuSortCurrent.setText(SortPopup.labelOf(sort))
        binding.menuAboutVersion.text =
            context.getString(R.string.version_label, BuildConfig.VERSION_NAME)
        val popup = Popups.create(binding.root, WIDTH_DP)
        binding.menuItemShowAll.accessibilityDelegate =
            object : View.AccessibilityDelegate() {
                override fun onInitializeAccessibilityNodeInfo(
                    host: View,
                    info: AccessibilityNodeInfo,
                ) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.className = Switch::class.java.name
                    info.isCheckable = true
                    info.isChecked = checked
                }
            }
        binding.menuItemShowAll.setOnClickListener {
            checked = !checked
            binding.switchShowAll.isChecked = checked
            onShowAllChanged(checked)
        }
        binding.menuItemSort.setOnClickListener {
            popup.dismiss()
            SortPopup.show(anchor, sort, onSortChanged)
        }
        binding.menuItemAbout.setOnClickListener {
            popup.dismiss()
            AboutDialog.show(context)
        }
        Popups.showAlignedRight(popup, anchor, WIDTH_DP, Y_OFFSET_DP)
    }
}
