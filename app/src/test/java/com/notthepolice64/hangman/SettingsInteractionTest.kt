package com.notthepolice64.hangman

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import com.notthepolice64.hangman.games.hangman.HangmanViewModel
import com.notthepolice64.hangman.games.hangman.SetupScreen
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

/** Drives the Settings and setup screens like a user would and checks the result. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class SettingsInteractionTest {

    @get:Rule
    val compose = createComposeRule()

    private fun repo() = SettingsRepository(RuntimeEnvironment.getApplication())

    private fun show(repo: SettingsRepository) {
        compose.setContent {
            val s by repo.state.collectAsState()
            HangmanTheme { SettingsScreen(s, repo) {} }
        }
    }

    @Test
    fun tappingRulesetsSwitchesBetweenThem() {
        val repo = repo()
        val id = repo.saveRuleset("Quick round", 12, 3)
        show(repo)
        compose.onNodeWithText("Quick round").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(id, repo.state.value.activeRulesetId)
        compose.onNodeWithText("Classic (default)").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(Ruleset.CLASSIC.id, repo.state.value.activeRulesetId)
    }

    @Test
    fun newRulesetWithDefaultsSavesAndBecomesActive() {
        val repo = repo()
        show(repo)
        compose.onNodeWithText("+ NEW RULESET").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Increase Wrong guesses allowed").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Decrease Character limit").performScrollTo().performClick()
        compose.onNodeWithText("SAVE & USE").performScrollTo().performClick()
        compose.waitForIdle()
        val s = repo.state.value
        assertEquals(2, s.rulesets.size)
        assertNotEquals(Ruleset.CLASSIC.id, s.activeRulesetId)
        assertEquals("Custom 1", s.activeRuleset.name)
        assertEquals(7, s.activeRuleset.maxErrors)
        assertEquals(29, s.activeRuleset.maxChars)
    }

    @Test
    fun blankNameStillSaves() {
        val repo = repo()
        show(repo)
        compose.onNodeWithText("+ NEW RULESET").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Custom 1").performTextClearance()
        compose.onNodeWithText("SAVE & USE").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("Custom 1", repo.state.value.activeRuleset.name)
    }

    @Test
    fun editingACustomRulesetUpdatesIt() {
        val repo = repo()
        val id = repo.saveRuleset("Quick round", 12, 3)
        show(repo)
        compose.onNodeWithText("Edit").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Increase Wrong guesses allowed").performScrollTo().performClick()
        compose.onNodeWithText("SAVE & USE").performScrollTo().performClick()
        compose.waitForIdle()
        val r = repo.state.value.rulesets.single { it.id == id }
        assertEquals(4, r.maxErrors)
        assertEquals(id, repo.state.value.activeRulesetId)
    }

    @Test
    fun secretWordIsVisibleByDefault() {
        val vm = HangmanViewModel()
        compose.setContent { HangmanTheme { SetupScreen(vm, Ruleset.CLASSIC) {} } }
        compose.onNodeWithText("HIDE").assertExists()
        compose.onNodeWithText("HIDE").performClick()
        compose.onNodeWithText("SHOW").assertExists()
    }
}
