package com.notthepolice64.hangman.core

import androidx.compose.runtime.Composable
import com.notthepolice64.hangman.games.hangman.HangmanFlow
import com.notthepolice64.hangman.settings.AppSettings

/**
 * A pass-and-play game that shares one phone. To add another game (checkers, chess, …),
 * implement this interface in its own package under `games/` and add it to [GameRegistry.games].
 * When more than one game is registered, "New game" shows a picker automatically.
 */
interface PassPlayGame {
    val id: String
    val title: String
    val players: IntRange
    val tagline: String

    /** Full-screen content for one session. [sessionKey] changes for every new session. */
    @Composable
    fun Content(settings: AppSettings, sessionKey: Int, onExit: () -> Unit)
}

object HangmanGame : PassPlayGame {
    override val id = "hangman"
    override val title = "Hangman"
    override val players = 2..2
    override val tagline = "One sets a word, the other guesses letters."

    @Composable
    override fun Content(settings: AppSettings, sessionKey: Int, onExit: () -> Unit) =
        HangmanFlow(settings, sessionKey, onExit)
}

object GameRegistry {
    val games: List<PassPlayGame> = listOf(HangmanGame)

    fun byId(id: String): PassPlayGame? = games.firstOrNull { it.id == id }
}
