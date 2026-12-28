package com.ringdroid.util

import android.Manifest
import android.app.AppOpsManager
import android.content.ActivityNotFoundException
import android.content.ContentUris
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.ContactsContract.Contacts
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.ringdroid.R

/**
 * Lets the user pick a contact with the system contact picker and assigns a ringtone to it. Must be
 * created while the activity is being initialized.
 */
class ContactRingtonePicker(
    private val activity: ComponentActivity,
    private val onDone: Runnable,
) {
    private val pickLauncher =
        activity.registerForActivityResult(ActivityResultContracts.PickContact()) {
            onContactPicked(it)
        }

    private val permissionLauncher =
        activity.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            launchPicker()
        }

    // The ringtone waiting for the user to pick a contact.
    private val pending = PendingAction(activity, "ContactRingtonePicker")

    fun pick(ringtoneUri: Uri) {
        pending.uri = ringtoneUri
        permissionLauncher.launch(Manifest.permission.WRITE_CONTACTS)
    }

    private fun launchPicker() {
        try {
            pickLauncher.launch(null)
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No contact picker available", e)
            pending.uri = null
            Toast.makeText(activity, R.string.no_contacts_app, Toast.LENGTH_LONG).show()
            onDone.run()
        }
    }

    private fun onContactPicked(contactUri: Uri?) {
        val ringtone = pending.uri
        pending.uri = null
        if (contactUri == null || ringtone == null) {
            onDone.run()
            return
        }
        if (!canWriteContacts()) {
            openContact(contactUri)
            onDone.run()
            return
        }
        RingdroidUtils.BACKGROUND.execute {
            var name: String? = null
            var error: RuntimeException? = null
            try {
                name = assign(contactUri, ringtone)
            } catch (e: SecurityException) {
                error = e
            } catch (e: IllegalArgumentException) {
                error = e
            }
            if (error != null) Log.e(TAG, "Failed to assign ringtone to $contactUri", error)
            activity.runOnUiThread { onAssigned(name, error) }
        }
    }

    private fun onAssigned(name: String?, error: RuntimeException?) {
        if (!activity.isFinishing && !activity.isDestroyed) {
            val message =
                if (name != null) {
                    activity.getString(R.string.success_contact_ringtone) + " " + name
                } else {
                    errorText(activity, error, R.string.assign_contact_failed)
                }
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
        }
        onDone.run()
    }

    // WRITE_CONTACTS ends at API 37; from 37.2, MANAGE_CONTACTS is granted in Settings as an app op.
    private fun canWriteContacts(): Boolean =
        activity.checkSelfPermission(Manifest.permission.WRITE_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED ||
            (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
                    Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.CINNAMON_BUN_2 &&
                    activity
                        .getSystemService(AppOpsManager::class.java)
                        .checkOpNoThrow(
                            AppOpsManager.OPSTR_MANAGE_CONTACTS,
                            Process.myUid(),
                            activity.packageName,
                        ) == AppOpsManager.MODE_ALLOWED
                )

    private fun openContact(contactUri: Uri) {
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, withoutUserId(contactUri)))
            Toast.makeText(activity, R.string.contact_ringtone_hint, Toast.LENGTH_LONG).show()
        } catch (e: ActivityNotFoundException) {
            Log.e(TAG, "No contacts app available", e)
            Toast.makeText(activity, R.string.no_contacts_app, Toast.LENGTH_LONG).show()
        }
    }

    // Some pickers return a user-qualified authority ("0@com.android.contacts") that contacts apps don't open.
    private fun withoutUserId(uri: Uri): Uri =
        uri.buildUpon().encodedAuthority(uri.encodedAuthority?.substringAfter('@')).build()

    /** Returns the contact's name, or null if [contactUri] didn't resolve to a contact. */
    private fun assign(contactUri: Uri, ringtone: Uri): String? {
        val (id, name) = lookUp(contactUri) ?: return null
        val uri = ContentUris.withAppendedId(Contacts.CONTENT_URI, id)
        val values = ContentValues().apply { put(Contacts.CUSTOM_RINGTONE, ringtone.toString()) }
        return if (activity.contentResolver.update(uri, values, null, null) > 0) name else null
    }

    // Some contact pickers return rows without the requested columns.
    private fun lookUp(contactUri: Uri): Pair<Long, String>? {
        val projection = arrayOf(Contacts._ID, Contacts.DISPLAY_NAME)
        return activity.contentResolver.query(contactUri, projection, null, null, null)?.use { c ->
            val idColumn = c.getColumnIndex(Contacts._ID)
            val nameColumn = c.getColumnIndex(Contacts.DISPLAY_NAME)
            if (idColumn >= 0 && c.moveToFirst() && !c.isNull(idColumn)) {
                val name = if (nameColumn >= 0) c.getString(nameColumn).orEmpty() else ""
                c.getLong(idColumn) to name
            } else {
                null
            }
        }
    }

    private companion object {
        const val TAG = "ContactRingtonePicker"
    }
}
