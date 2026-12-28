package com.ringdroid.activity

import android.app.Activity
import android.app.RecoverableSecurityException
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import com.ringdroid.R
import com.ringdroid.databinding.DialogConfirmDeleteBinding
import com.ringdroid.util.PendingAction
import com.ringdroid.util.RingdroidUtils
import com.ringdroid.util.createDialog
import com.ringdroid.util.errorText
import java.io.File

/**
 * Deletes audio files, asking for the system's consent where Android requires it. Must be created
 * while the activity is being initialized.
 */
internal class AudioDeleter(
    private val activity: ComponentActivity,
    private val onDeleted: () -> Unit,
) {
    // The file waiting for the user's consent on Android 10.
    private val pending = PendingAction(activity, "AudioDeleter")
    private val consentLauncher =
        activity.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { result ->
            val pendingUri = pending.uri
            pending.uri = null
            if (result.resultCode == Activity.RESULT_OK) {
                if (pendingUri != null) deleteFromMediaStore(pendingUri) else onDeleted()
            }
        }

    fun delete(uri: Uri, filePath: String?, title: String?) {
        if (activity.isFinishing || activity.isDestroyed) {
            return
        }
        // From Android 11 the system shows its own confirmation.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val request = MediaStore.createDeleteRequest(activity.contentResolver, listOf(uri))
                consentLauncher.launch(IntentSenderRequest.Builder(request).build())
            } catch (e: IllegalArgumentException) {
                showFailed(e)
            } catch (e: SecurityException) {
                showFailed(e)
            }
            return
        }

        val binding = DialogConfirmDeleteBinding.inflate(activity.layoutInflater)
        val name = title?.takeIf { it.isNotEmpty() } ?: filePath?.substringAfterLast('/').orEmpty()
        binding.deleteMessage.text = activity.getString(R.string.confirm_delete_message, name)
        val dialog =
            createDialog(activity, binding.root)
        binding.btnCancel.setOnClickListener { dialog.dismiss() }
        binding.btnConfirmDelete.setOnClickListener {
            dialog.dismiss()
            val file =
                filePath?.takeIf {
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.Q
                }?.let { path -> File(path) }
            deleteFromMediaStore(uri, file)
        }
        dialog.show()
    }

    private fun deleteFromMediaStore(uri: Uri, file: File? = null) {
        val resolver = activity.contentResolver
        RingdroidUtils.BACKGROUND.execute {
            if (file != null && !file.delete()) {
                Log.w(TAG, "Failed to delete $file")
            }
            var deleted = false
            var error: RuntimeException? = null
            try {
                deleted = resolver.delete(uri, null, null) > 0
            } catch (e: SecurityException) {
                error = e
            } catch (e: IllegalArgumentException) {
                error = e
            } catch (e: IllegalStateException) {
                error = e
            } catch (e: UnsupportedOperationException) {
                error = e
            }
            activity.runOnUiThread { onDeleteFinished(uri, deleted, error) }
        }
    }

    private fun onDeleteFinished(uri: Uri, deleted: Boolean, error: RuntimeException?) {
        when {
            activity.isFinishing || activity.isDestroyed -> Unit

            deleted -> onDeleted()

            error is SecurityException && Build.VERSION.SDK_INT == Build.VERSION_CODES.Q ->
                requestConsent(uri, error)

            else -> showFailed(error)
        }
    }

    // On Android 10 the user can allow deleting another app's file.
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun requestConsent(uri: Uri, e: SecurityException) {
        val recoverable = e as? RecoverableSecurityException
        if (recoverable != null) {
            pending.uri = uri
            consentLauncher.launch(
                IntentSenderRequest.Builder(recoverable.userAction.actionIntent).build(),
            )
        } else {
            showFailed(e)
        }
    }

    private fun showFailed(cause: RuntimeException?) {
        Log.e(TAG, "Delete failed", cause)
        Toast
            .makeText(
                activity,
                errorText(activity, cause, R.string.delete_failed),
                Toast.LENGTH_SHORT,
            )
            .show()
    }

    private companion object {
        const val TAG = "AudioDeleter"
    }
}
