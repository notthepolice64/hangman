package com.notthepolice64.hangman

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.notthepolice64.hangman.core.GameRegistry
import com.notthepolice64.hangman.ui.AppBackground
import com.notthepolice64.hangman.ui.GamePickerScreen
import com.notthepolice64.hangman.ui.HangmanTheme
import com.notthepolice64.hangman.ui.MainMenuScreen
import com.notthepolice64.hangman.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private val appVm: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HangmanTheme {
                val settings by appVm.settings.state.collectAsState()
                AppBackground(settings.wallpaper) {
                    AnimatedContent(
                        targetState = appVm.screen,
                        transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(200)) },
                        label = "screen",
                    ) { screen ->
                        when (screen) {
                            Screen.Menu -> MainMenuScreen(
                                settings = settings,
                                onNewGame = appVm::newGame,
                                onSettings = appVm::openSettings,
                            )
                            Screen.Settings -> SettingsScreen(
                                settings = settings,
                                repo = appVm.settings,
                                onBack = appVm::toMenu,
                            )
                            Screen.PickGame -> GamePickerScreen(
                                onPick = appVm::pickGame,
                                onBack = appVm::toMenu,
                            )
                            is Screen.Playing -> {
                                val game = GameRegistry.byId(screen.gameId)
                                if (game == null) {
                                    MainMenuScreen(settings, appVm::newGame, appVm::openSettings)
                                } else {
                                    game.Content(settings, screen.sessionKey, appVm::toMenu)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
