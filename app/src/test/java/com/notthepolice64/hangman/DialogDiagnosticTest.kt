package com.notthepolice64.hangman

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.IdlingPolicies
import com.notthepolice64.hangman.ui.HangmanTheme
import com.notthepolice64.hangman.ui.RulesetEditor
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

/** Temporary: which part of the ruleset editor never lets Compose go idle? */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class DialogDiagnosticTest {
    @get:Rule
    val compose = createComposeRule()

    @Before
    fun shortTimeout() {
        IdlingPolicies.setMasterPolicyTimeout(6, TimeUnit.SECONDS)
    }

    private fun idle(content: @Composable () -> Unit) {
        compose.setContent { HangmanTheme { content() } }
        compose.waitForIdle()
    }

    @Test fun a_sliderAlone() = idle { Slider(value = 30f, onValueChange = {}, valueRange = 3f..60f, steps = 56) }

    @Test fun b_sliderNoStepsInDialog() = idle {
        AlertDialog({}, confirmButton = { TextButton({}) { Text("Save") } }, text = { Slider(30f, {}, valueRange = 3f..60f) })
    }

    @Test fun c_sliderStepsInDialog() = idle {
        AlertDialog({}, confirmButton = { TextButton({}) { Text("Save") } }, text = { Slider(30f, {}, valueRange = 3f..60f, steps = 56) })
    }

    @Test fun d_textFieldInDialog() = idle {
        AlertDialog({}, confirmButton = { TextButton({}) { Text("Save") } }, text = { Column { OutlinedTextField("", {}) } })
    }

    @Test fun e_fullEditor() = idle { RulesetEditor(initial = null, onDismiss = {}, onSave = { _, _, _ -> }) }
}
