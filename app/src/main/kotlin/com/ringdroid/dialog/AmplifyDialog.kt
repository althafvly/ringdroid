package com.ringdroid.dialog

import android.content.Context
import android.view.LayoutInflater
import android.widget.SeekBar
import com.ringdroid.R
import com.ringdroid.databinding.DialogAmplifyBinding
import com.ringdroid.util.createDialog

/** Lets the user pick an output volume between 10% and the seek bar maximum. */
internal object AmplifyDialog {
    private const val MIN_PERCENT = 10
    private const val PERCENT = 100f

    fun show(context: Context, currentFactor: Float, onApply: (Float) -> Unit) {
        val binding = DialogAmplifyBinding.inflate(LayoutInflater.from(context))
        val current = maxOf(MIN_PERCENT, (currentFactor * PERCENT).toInt())
        binding.amplifySeekbar.progress = current
        binding.amplifyPercentageText.text = formatPercent(context, current)
        binding.amplifyMinimum.text = formatPercent(context, MIN_PERCENT)
        binding.amplifyNormal.text = formatPercent(context, PERCENT.toInt())
        binding.amplifyMaximum.text = formatPercent(context, binding.amplifySeekbar.max)

        val dialog =
            createDialog(context, binding.root)
        binding.amplifySeekbar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean,
                ) {
                    if (progress < MIN_PERCENT) {
                        seekBar.progress = MIN_PERCENT
                    }
                    binding.amplifyPercentageText.text =
                        formatPercent(context, maxOf(progress, MIN_PERCENT))
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) = Unit

                override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
            },
        )
        binding.btnCancel.setOnClickListener { dialog.dismiss() }
        binding.btnApply.setOnClickListener {
            onApply(binding.amplifySeekbar.progress / PERCENT)
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun formatPercent(context: Context, percent: Int) =
        context.getString(R.string.percentage, percent)
}
