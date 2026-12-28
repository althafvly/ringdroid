package com.ringdroid.dialog

import android.content.Context
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.LayoutInflater
import androidx.core.text.bold
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import com.ringdroid.BuildConfig
import com.ringdroid.R
import com.ringdroid.databinding.AboutDialogBinding
import com.ringdroid.util.createDialog

object AboutDialog {
    fun show(context: Context) {
        val binding = AboutDialogBinding.inflate(LayoutInflater.from(context))
        binding.aboutVersion.text =
            context.getString(R.string.version_label, BuildConfig.VERSION_NAME)
        binding.aboutText.text = aboutText(context)
        binding.aboutText.movementMethod = LinkMovementMethod.getInstance()

        val dialog = createDialog(context, binding.root)
        binding.buttonAboutOk.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun aboutText(context: Context): CharSequence {
        val url = context.getString(R.string.about_source_url)
        return buildSpannedString {
            append(context.getString(R.string.about_description)).append("\n\n")
            bold { append(context.getString(R.string.about_developers_title)) }.append('\n')
            append(context.getString(R.string.about_developers)).append("\n\n")
            append(context.getString(R.string.about_copyright)).append('\n')
            append(context.getString(R.string.about_license)).append('\n')
            append(context.getString(R.string.about_source_title)).append(' ')
            inSpans(URLSpan(url)) { append(url.removePrefix("https://")) }
        }
    }
}
