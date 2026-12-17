package com.get.detail.rentdesk.ui.voice

import android.content.Context
import android.content.ContextWrapper
import android.util.AttributeSet
import com.get.detail.rentdesk.R
import com.get.detail.rentdesk.ui.MainActivity
import com.google.android.material.textfield.TextInputLayout

class VoiceInputLayout(context: Context, attrs: AttributeSet) : TextInputLayout(context, attrs) {
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val field = editText ?: return
        if (!field.isEnabled || !field.isFocusable) return
        val activity = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<MainActivity>().firstOrNull() ?: return

        errorIconDrawable = null
        endIconMode = END_ICON_CUSTOM
        setEndIconDrawable(R.drawable.ic_microphone_24)
        endIconContentDescription = context.getString(R.string.dictate_field, hint)
        isEndIconCheckable = false
        setEndIconOnClickListener { activity.voiceEntry.start(this) }
    }
}
