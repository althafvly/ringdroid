package com.ringdroid.activity

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.ComponentActivity
import com.ringdroid.R
import com.ringdroid.data.Clip
import com.ringdroid.databinding.DialogProgressBinding
import com.ringdroid.dialog.AfterSaveActionDialog
import com.ringdroid.dialog.FileSaveDialog
import com.ringdroid.soundfile.SoundFile
import com.ringdroid.util.ContactRingtonePicker
import com.ringdroid.util.DefaultSoundSetter
import com.ringdroid.util.createDialog
import com.ringdroid.util.shareAudio
import com.ringdroid.util.showErrorAlert
import com.ringdroid.viewmodel.SaveViewModel

/**
 * Asks for a name and kind, shows the progress of the view model's save, then offers the
 * follow-up actions for that kind. Must be created while the activity is being initialized.
 */
internal class SaveFlow(
    private val activity: ComponentActivity,
    viewModelLazy: Lazy<SaveViewModel>,
) : SaveViewModel.Listener {
    private val viewModel by viewModelLazy
    private val contactPicker = ContactRingtonePicker(activity) { activity.finish() }
    private val defaultSoundSetter = DefaultSoundSetter(activity) { activity.finish() }
    private var progressDialog: AlertDialog? = null
    private var followUpShown = false

    fun start(soundFile: SoundFile, title: String?, gain: Float, clip: Clip) {
        FileSaveDialog(activity, title) { newTitle, kind ->
            viewModel.save(soundFile, newTitle, gain, kind, clip)
            onSaveStateChanged()
        }.show()
    }

    /** Shows the state of a save, including one started before the activity was recreated. */
    fun attach() {
        viewModel.events.listener = this
        onSaveStateChanged()
    }

    fun detach() {
        viewModel.events.listener = null
        progressDialog?.dismiss()
        progressDialog = null
    }

    override fun onSaveStateChanged() {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        if (viewModel.isSaving) {
            if (progressDialog == null) {
                progressDialog =
                    createDialog(
                        activity,
                        DialogProgressBinding.inflate(activity.layoutInflater).root,
                        cancelable = false,
                    ).also { it.show() }
            }
            return
        }
        progressDialog?.dismiss()
        progressDialog = null
        // Keep the editor open on errors so the selection isn't lost.
        viewModel.takeError()?.let { showErrorAlert(activity, it) }
        val uri = viewModel.savedUri
        if (uri != null && !followUpShown) {
            followUpShown = true
            showFollowUp(uri)
        }
    }

    private fun showFollowUp(uri: Uri) {
        // When picking content for another app, just return the file. Otherwise set no result:
        // finishing with a URI grant nobody reads can throw if the system refuses the grant.
        if (activity.intent.getBooleanExtra(
                RingdroidEditActivity.EXTRA_WAS_GET_CONTENT_INTENT,
                false,
            )
        ) {
            activity.setResult(
                Activity.RESULT_OK,
                Intent().setData(uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            )
            activity.finish()
            return
        }
        val isRingtone = viewModel.fileKind == FileSaveDialog.FILE_KIND_RINGTONE
        val isNotification = viewModel.fileKind == FileSaveDialog.FILE_KIND_NOTIFICATION
        val message =
            when {
                isRingtone -> R.string.what_to_do_with_ringtone
                isNotification -> R.string.set_default_notification
                else -> null
            }
        AfterSaveActionDialog(
            activity,
            message,
            isRingtone || isNotification,
            isRingtone,
        ) { action ->
            onFollowUpChosen()
            when (action) {
                AfterSaveActionDialog.ACTION_MAKE_DEFAULT -> {
                    val type =
                        if (isRingtone) {
                            RingtoneManager.TYPE_RINGTONE
                        } else {
                            RingtoneManager.TYPE_NOTIFICATION
                        }
                    defaultSoundSetter.set(type, uri)
                }

                AfterSaveActionDialog.ACTION_CHOOSE_CONTACT -> {
                    contactPicker.pick(uri)
                }

                AfterSaveActionDialog.ACTION_SHARE -> {
                    shareAudio(activity, uri)
                    activity.finish()
                }

                else -> {
                    activity.finish()
                }
            }
        }.show()
    }

    // A recreated editor shouldn't offer the follow-up again once one was chosen.
    private fun onFollowUpChosen() {
        viewModel.savedUri = null
    }
}
