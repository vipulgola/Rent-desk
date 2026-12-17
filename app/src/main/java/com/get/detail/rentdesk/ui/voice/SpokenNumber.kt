package com.get.detail.rentdesk.ui.voice

import java.text.DecimalFormatSymbols
import java.util.Locale

internal object SpokenNumber {
    private fun asciiDigits(text: String) = text.trim().map { char ->
        char.digitToIntOrNull()?.digitToChar() ?: char
    }.joinToString("")

    fun identifier(text: String, length: Int): String? {
        val digits = asciiDigits(text)
        if (!digits.matches(Regex("[0-9]+(?:[ -][0-9]+)*"))) return null
        return digits.filter { it in '0'..'9' }.takeIf { it.length == length }
    }

    fun numericText(text: String, locale: Locale, decimal: Boolean): String? {
        val symbols = DecimalFormatSymbols.getInstance(locale)
        val group = Regex.escape(symbols.groupingSeparator.toString())
        val point = Regex.escape(symbols.decimalSeparator.toString())
        val international = "[0-9]{1,3}(?:${group}[0-9]{3})+"
        val indian = "[0-9]{1,2}(?:${group}[0-9]{2})*${group}[0-9]{3}"
        val integral = if (locale.country == "IN") "(?:[0-9]+|$international|$indian)"
            else "(?:[0-9]+|$international)"
        val fraction = if (decimal) "(?:${point}[0-9]+)?" else ""
        val digits = asciiDigits(text)
        if (!digits.matches(Regex(integral + fraction))) return null
        return digits.replace(symbols.groupingSeparator.toString(), "")
            .replace(symbols.decimalSeparator, '.')
    }
}
