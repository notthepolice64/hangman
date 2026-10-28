package com.notthepolice64.hangman

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.github.takahirom.roborazzi.captureRoboImage
import com.notthepolice64.hangman.games.hangman.FigurePlanner
import com.notthepolice64.hangman.games.hangman.HandoffScreen
import com.notthepolice64.hangman.games.hangman.HangmanFigure
import com.notthepolice64.hangman.games.hangman.HangmanViewModel
import com.notthepolice64.hangman.games.hangman.PlayScreen
import com.notthepolice64.hangman.games.hangman.SetupScreen
import com.notthepolice64.hangman.settings.Ruleset
import com.notthepolice64.hangman.settings.SettingsRepository
import com.notthepolice64.hangman.settings.Wallpapers
import com.notthepolice64.hangman.ui.AppBackground
import com.notthepolice64.hangman.ui.HangmanTheme
import com.notthepolice64.hangman.ui.MainMenuScreen
import com.notthepolice64.hangman.ui.Pal
import com.notthepolice64.hangman.ui.SettingsScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders real screens on the JVM and writes PNGs to app/build/screens/ for visual review.
 * These are review captures, not golden-image comparisons.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h852dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val compose = createComposeRule()

    private fun shot(name: String, wallpaperId: String, settleMs: Long = 4000, content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            HangmanTheme { AppBackground(Wallpapers.byId(wallpaperId)) { content() } }
        }
        compose.mainClock.advanceTimeBy(settleMs)
        // Let off-main-thread thumbnail decoding finish, then flush frames.
        Thread.sleep(400)
        compose.mainClock.advanceTimeBy(500)
        compose.onRoot().captureRoboImage("build/screens/$name.png")
    }

    private fun repo() = SettingsRepository(RuntimeEnvironment.getApplication())

    private fun playing(secret: String, hint: String, rules: Ruleset, guesses: String) =
        HangmanViewModel().apply {
            draftSecret = secret
            draftHint = hint
            check(submitSecret(rules))
            startGuessing()
            guesses.forEach { guess(it) }
        }

    @Test
    fun menu() {
        val s = repo().state.value
        shot("01_menu", "treehouse_falls") { MainMenuScreen(s, {}, {}) }
    }

    @Test
    @Config(qualifiers = "w393dp-h1900dp-xxhdpi")
    fun settings() {
        val r = repo()
        r.saveRuleset("Quick round", 12, 3)
        r.saveRuleset("Marathon phrase", 60, 12)
        r.setWallpaper("command_hall")
        shot("02_settings", "command_hall") { SettingsScreen(r.state.value, r, {}) }
    }

    @Test
    fun setup() {
        val vm = HangmanViewModel().apply {
            draftSecret = "SHOOTING STAR"
            draftHint = "Make a wish"
        }
        shot("03_setup", "starship_lounge") { SetupScreen(vm, Ruleset.CLASSIC) {} }
    }

    @Test
    fun handoff() {
        val vm = HangmanViewModel().apply {
            draftSecret = "SHOOTING STAR"
            draftHint = "Make a wish"
            submitSecret(Ruleset.CLASSIC)
        }
        shot("04_handoff", "shielded_grove") { HandoffScreen(vm) }
    }

    @Test
    fun playMidGame() {
        val vm = playing("Treasure map", "X marks the spot", Ruleset.CLASSIC, "EAZTQ")
        shot("05_play_mid", "launch_deck") { PlayScreen(vm) {} }
    }

    @Test
    fun playLost() {
        val vm = playing("Roller coaster", "Theme park ride", Ruleset.CLASSIC, "EOXZQJKW")
        shot("06_play_lost", "landing_pad") { PlayScreen(vm) {} }
    }

    @Test
    fun playWon() {
        val vm = playing("Rock 'n' roll", "", Ruleset.CLASSIC, "ROCKXNL")
        shot("07_play_won", "treehouse_falls", settleMs = 2350) { PlayScreen(vm) {} }
    }

    @Test
    fun playTwelveErrorRules() {
        val rules = Ruleset("m", "Marathon", 60, 12)
        val vm = playing(
            "Waterfalls tumble beside the treehouse on misty mornings",
            "Morning at the tree base",
            rules,
            "EAJQXZVK",
        )
        shot("08_play_long_12", "command_hall") { PlayScreen(vm) {} }
    }

    /** Frames of the win celebration: drop from the noose, limbs grow, then the dance. */
    @Test
    fun winSequenceFrames() {
        val won = mutableStateOf(false)
        val plan = FigurePlanner.plan(6)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            HangmanTheme {
                Box(Modifier.background(Pal.Ink).padding(8.dp)) {
                    HangmanFigure(plan, errors = 2, lost = false, won = won.value, modifier = Modifier.size(240.dp))
                }
            }
        }
        compose.mainClock.advanceTimeBy(2000)
        compose.onRoot().captureRoboImage("build/screens/win_0_before.png")
        won.value = true
        var t = 0L
        listOf(450L, 950L, 1500L, 2000L, 2150L, 2375L, 2600L).forEachIndexed { i, at ->
            compose.mainClock.advanceTimeBy(at - t)
            t = at
            compose.onRoot().captureRoboImage("build/screens/win_${i + 1}_${at}ms.png")
        }
    }

    @Test
    @Config(qualifiers = "w393dp-h1900dp-xxhdpi")
    fun settingsRulesetEditorOpen() {
        val r = repo()
        r.saveRuleset("Quick round", 12, 3)
        compose.mainClock.autoAdvance = false
        compose.setContent {
            HangmanTheme { AppBackground(Wallpapers.byId("shielded_grove")) { SettingsScreen(r.state.value, r, {}) } }
        }
        compose.mainClock.advanceTimeBy(1000)
        compose.onNodeWithText("+ NEW RULESET").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(1500)
        Thread.sleep(400)
        compose.mainClock.advanceTimeBy(500)
        compose.onRoot().captureRoboImage("build/screens/02b_settings_editor.png")
    }
}
