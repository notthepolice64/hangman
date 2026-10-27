package com.notthepolice64.hangman

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.notthepolice64.hangman.games.hangman.HandoffScreen
import com.notthepolice64.hangman.games.hangman.HangmanViewModel
import com.notthepolice64.hangman.games.hangman.PlayScreen
import com.notthepolice64.hangman.games.hangman.SetupScreen
import com.notthepolice64.hangman.settings.Ruleset
import com.notthepolice64.hangman.settings.SettingsRepository
import com.notthepolice64.hangman.settings.Wallpapers
import com.notthepolice64.hangman.ui.AppBackground
import com.notthepolice64.hangman.ui.HangmanTheme
import com.notthepolice64.hangman.ui.MainMenuScreen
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
}
