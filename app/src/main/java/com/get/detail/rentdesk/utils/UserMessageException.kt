package com.get.detail.rentdesk.utils

import android.content.Context
import androidx.annotation.StringRes

/** Carries validation failures to the UI, where the active app language is available. */
internal class UserMessageException(@get:StringRes val resource: Int, vararg val arguments: Any) :
    IllegalArgumentException()

internal fun requireUserInput(valid: Boolean, @StringRes message: Int, vararg arguments: Any) {
    if (!valid) throw UserMessageException(message, *arguments)
}

internal fun Throwable.userMessage(context: Context, @StringRes fallback: Int): String =
    if (this is UserMessageException) context.getString(resource, *arguments)
    else context.getString(fallback)
