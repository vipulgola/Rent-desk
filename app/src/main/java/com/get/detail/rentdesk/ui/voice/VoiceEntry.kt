package com.get.detail.rentdesk.ui.voice

import androidx.core.app.LocaleManagerCompat
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.icu.text.MessageFormat
import android.speech.RecognizerIntent
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import com.get.detail.rentdesk.R
import com.get.detail.rentdesk.ui.MainActivity
import java.text.ParsePosition
import java.util.Locale

internal class VoiceEntry(private val activity: MainActivity) {
    private val preferences by lazy { activity.getSharedPreferences("voice_entry", Context.MODE_PRIVATE) }
    private val tags = listOf("device", "hi-IN", "en-IN")
    private var target: VoiceInputLayout? = null
    private val recognizer = activity.registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val layout = target
        target = null
        if (result.resultCode == Activity.RESULT_CANCELED) return@registerForActivityResult
        if (layout == null || !layout.isAttachedToWindow) return@registerForActivityResult
        val field = layout.editText ?: return@registerForActivityResult
        if (!field.isEnabled) return@registerForActivityResult
        val transcript = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
        if (result.resultCode != Activity.RESULT_OK || transcript.isNullOrEmpty()) {
            toast(R.string.voice_retry)
            return@registerForActivityResult
        }
        val value = fieldValue(field, transcript)
        if (value == null) {
            layout.error = activity.getString(R.string.voice_invalid_number)
            return@registerForActivityResult
        }
        layout.error = null
        field.setText(value)
        field.setSelection(field.length())
        field.requestFocus()
    }

    fun chooseLanguage(onSelected: () -> Unit = {}) {
        val device = phoneLocale()
        val labels = arrayOf(
            activity.getString(R.string.voice_phone_language, device.getDisplayLanguage(device)),
            activity.getString(R.string.language_hindi),
            activity.getString(R.string.language_english)
        )
        val selected = tags.indexOf(preferences.getString("language", "device"))
        AlertDialog.Builder(activity)
            .setTitle(R.string.voice_language)
            .setSingleChoiceItems(labels, selected) { dialog, index ->
                preferences.edit().putString("language", tags[index]).apply()
                dialog.dismiss()
                onSelected()
            }.show()
    }

    fun start(layout: VoiceInputLayout) {
        if (preferences.contains("language")) launch(layout)
        else chooseLanguage { launch(layout) }
    }

    private fun phoneLocale(): Locale = LocaleManagerCompat.getSystemLocales(activity)[0] ?: Locale.getDefault()

    private fun locale(): Locale = when (val tag = preferences.getString("language", "device")) {
        null, "device" -> phoneLocale()
        else -> Locale.forLanguageTag(tag)
    }

    private fun launch(layout: VoiceInputLayout) {
        if (!layout.isAttachedToWindow || target != null) return
        target = layout
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, layout.hint.toString())
        }
        try {
            recognizer.launch(intent)
        } catch (_: ActivityNotFoundException) {
            target = null
            toast(R.string.voice_unavailable)
        } catch (_: SecurityException) {
            target = null
            toast(R.string.voice_unavailable)
        }
    }

    private fun fieldValue(field: EditText, transcript: String): String? {
        if (field.id == R.id.et_aadhaar_number) return SpokenNumber.identifier(transcript, 12)
        if (field.inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_PHONE) {
            return SpokenNumber.identifier(transcript, 10)
        }
        if (field.inputType and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_NUMBER) return transcript
        val decimal = field.inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0
        val language = locale()
        SpokenNumber.numericText(transcript, language, decimal)?.let { return it }

        // Some recognizers return number words instead of digits.
        if (transcript.none(Char::isLetter) || transcript.any(Char::isDigit)) return null
        val position = ParsePosition(0)
        val format = MessageFormat("{0,spellout}", language)
        val number = format.parse(transcript.lowercase(language), position)?.firstOrNull() as? Number ?: return null
        if (position.index != transcript.length) return null
        val value = number.toString().toBigDecimalOrNull()?.stripTrailingZeros() ?: return null
        if (value.signum() < 0 || (!decimal && value.scale() > 0)) return null
        return value.toPlainString()
    }

    private fun toast(message: Int) = Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
}
