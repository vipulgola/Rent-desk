package com.get.detail.rentdesk

import android.app.Activity
import android.app.Instrumentation
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.speech.RecognizerIntent
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.get.detail.rentdesk.databinding.DialogDepositBinding
import com.get.detail.rentdesk.ui.MainActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VoiceEntryTest {
    @Test fun dictatedDepositStaysEditableAndCancellationPreservesIt() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val preferences = instrumentation.targetContext.getSharedPreferences("voice_entry", Context.MODE_PRIVATE)
        val previousLanguage = preferences.getString("language", null)
        preferences.edit().putString("language", "hi-IN").commit()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var fields: DialogDepositBinding
                scenario.onActivity { activity ->
                    fields = DialogDepositBinding.inflate(activity.layoutInflater)
                    fields.etDepositReceived.setText("100")
                    AlertDialog.Builder(activity).setView(fields.root).show()
                }

                fun recognize(code: Int, transcript: String? = null) {
                    val data = transcript?.let {
                        Intent().putStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS, arrayListOf(it))
                    }
                    val monitor = instrumentation.addMonitor(
                        IntentFilter(RecognizerIntent.ACTION_RECOGNIZE_SPEECH),
                        Instrumentation.ActivityResult(code, data), true
                    )
                    try {
                        scenario.onActivity {
                            fields.tilDepositReceived.findViewById<View>(
                                com.google.android.material.R.id.text_input_end_icon
                            ).performClick()
                        }
                        instrumentation.waitForIdleSync()
                        assertEquals(1, monitor.hits)
                    } finally {
                        instrumentation.removeMonitor(monitor)
                    }
                }
                recognize(Activity.RESULT_OK, "पाँच सौ")
                scenario.onActivity { assertEquals("500", fields.etDepositReceived.text.toString()) }
                recognize(Activity.RESULT_CANCELED)
                scenario.onActivity { assertEquals("500", fields.etDepositReceived.text.toString()) }
            }
        } finally {
            preferences.edit().putString("language", previousLanguage).commit()
        }
    }
}
