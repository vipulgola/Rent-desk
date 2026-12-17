package com.get.detail.rentdesk.ui

import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.get.detail.rentdesk.R

internal fun showAppLanguagePicker(context: Context) {
    val tags = listOf("", "hi", "en")
    val active = AppCompatDelegate.getApplicationLocales()[0]?.language.orEmpty()
    val labels = arrayOf(
        context.getString(R.string.language_system_default),
        context.getString(R.string.language_hindi),
        context.getString(R.string.language_english)
    )
    AlertDialog.Builder(context)
        .setTitle(R.string.app_language)
        .setSingleChoiceItems(labels, tags.indexOf(active)) { dialog, index ->
            dialog.dismiss()
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[index]))
        }
        .show()
}
