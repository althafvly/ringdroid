package com.ringdroid.dialog

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import com.ringdroid.databinding.AfterSaveActionBinding
import com.ringdroid.util.createDialog

/**
 * Offers the actions for a saved file: make it the default, assign it to a contact, share it, or
 * do nothing. [message] and the first two actions are shown only when given or allowed.
 */
class AfterSaveActionDialog(
    context: Context,
    @StringRes message: Int?,
    canMakeDefault: Boolean,
    canChooseContact: Boolean,
    private val listener: (Int) -> Unit,
) {
    private val dialog: AlertDialog

    init {
        val binding = AfterSaveActionBinding.inflate(LayoutInflater.from(context))
        binding.afterSaveMessage.isVisible = message != null
        message?.let { binding.afterSaveMessage.setText(it) }
        binding.buttonMakeDefault.isVisible = canMakeDefault
        binding.buttonChooseContact.isVisible = canChooseContact
        binding.buttonMakeDefault.setOnClickListener { closeAndSendResult(ACTION_MAKE_DEFAULT) }
        binding.buttonChooseContact.setOnClickListener { closeAndSendResult(ACTION_CHOOSE_CONTACT) }
        binding.buttonShare.setOnClickListener { closeAndSendResult(ACTION_SHARE) }
        binding.buttonDoNothing.setOnClickListener { closeAndSendResult(ACTION_DO_NOTHING) }
        dialog = createDialog(context, binding.root)
    }

    private fun closeAndSendResult(action: Int) {
        dialog.dismiss()
        listener(action)
    }

    fun show() {
        dialog.show()
    }

    companion object {
        const val ACTION_MAKE_DEFAULT = 1
        const val ACTION_CHOOSE_CONTACT = 2
        const val ACTION_DO_NOTHING = 3
        const val ACTION_SHARE = 4
    }
}
