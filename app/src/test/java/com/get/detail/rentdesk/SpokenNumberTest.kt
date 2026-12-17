package com.get.detail.rentdesk

import com.get.detail.rentdesk.ui.voice.SpokenNumber
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class SpokenNumberTest {
    private val hindi = Locale.forLanguageTag("hi-IN")

    @Test fun normalizesHindiDigitsAndIndianGrouping() {
        assertEquals("125000.50", SpokenNumber.numericText("१,२५,०००.५०", hindi, true))
        assertEquals("125000", SpokenNumber.numericText("125,000", hindi, false))
        assertEquals("12.5", SpokenNumber.numericText("12,5", Locale.GERMANY, true))
    }

    @Test fun rejectsPartialOrAmbiguousNumbers() {
        for (text in listOf("-12", "12 to 15", "2.5", "12,50", "5 6")) {
            assertNull(SpokenNumber.numericText(text, hindi, false))
        }
    }

    @Test fun preservesAllIdentifierDigits() {
        assertEquals("0123456789", SpokenNumber.identifier("०१२३४ ५६७८९", 10))
        assertNull(SpokenNumber.identifier("12345678901", 10))
        assertNull(SpokenNumber.identifier("12345.67890", 10))
    }
}
