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
import com.ringdroid.util.createDialog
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
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && filePath != null) {
                val file = File(filePath)
                if (!file.delete()) {
                    Log.w(TAG, "Failed to delete $file")
                }
            }
            deleteFromMediaStore(uri)
        }
        dialog.show()
    }

    private fun deleteFromMediaStore(uri: Uri) {
        try {
            if (activity.contentResolver.delete(uri, null, null) == 0) {
                showFailed(null)
            } else {
                onDeleted()
            }
        } catch (e: SecurityException) {
            if (Build.VERSION.SDK_INT ==
                Build.VERSION_CODES.Q
            ) {
                requestConsent(uri, e)
            } else {
                showFailed(e)
            }
        } catch (e: IllegalArgumentException) {
            showFailed(e)
        } catch (e: IllegalStateException) {
            showFailed(e)
        } catch (e: UnsupportedOperationException) {
            showFailed(e)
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
        Toast.makeText(activity, R.string.delete_failed, Toast.LENGTH_SHORT).show()
    }

    private companion object {
        const val TAG = "AudioDeleter"
    }
}
