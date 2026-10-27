package com.notthepolice64.hangman

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.notthepolice64.hangman.settings.Ruleset
import com.notthepolice64.hangman.settings.SettingsRepository
import com.notthepolice64.hangman.ui.HangmanTheme
import com.notthepolice64.hangman.ui.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Drives the Settings screen like a user would and checks the stored result. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class SettingsInteractionTest {

    @get:Rule
    val compose = createComposeRule()

    private fun show(repo: SettingsRepository) {
        compose.setContent {
            val s by repo.state.collectAsState()
            HangmanTheme { SettingsScreen(s, repo) {} }
        }
    }

    @Test
    fun tappingACustomRulesetSelectsIt() {
        val repo = SettingsRepository(RuntimeEnvironment.getApplication())
        val id = repo.saveRuleset("Quick round", 12, 3)
        show(repo)
        compose.onNodeWithText("Quick round").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(id, repo.state.value.activeRulesetId)
    }

    @Test
    fun newRulesetDialogCreatesAndSelectsRuleset() {
        val repo = SettingsRepository(RuntimeEnvironment.getApplication())
        show(repo)
        compose.onNodeWithText("+ NEW RULESET").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Save").performClick()
        compose.waitForIdle()
        assertEquals(2, repo.state.value.rulesets.size)
        assertNotEquals(Ruleset.CLASSIC.id, repo.state.value.activeRulesetId)
    }
}
