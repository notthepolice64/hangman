package com.notthepolice64.hangman

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.notthepolice64.hangman.core.GameRegistry
import com.notthepolice64.hangman.settings.SettingsRepository

sealed interface Screen {
    data object Menu : Screen
    data object Settings : Screen
    data object PickGame : Screen
    data class Playing(val gameId: String, val sessionKey: Int) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val settings = SettingsRepository(app)

    var screen by mutableStateOf<Screen>(Screen.Menu)
        private set
    private var sessionCounter by mutableIntStateOf(0)

    fun newGame() {
        val games = GameRegistry.games
        screen = if (games.size == 1) start(games.first().id) else Screen.PickGame
    }

    fun pickGame(id: String) {
        screen = start(id)
    }

    private fun start(id: String): Screen {
        sessionCounter++
        return Screen.Playing(id, sessionCounter)
    }

    fun openSettings() {
        screen = Screen.Settings
    }

    fun toMenu() {
        screen = Screen.Menu
    }
}
