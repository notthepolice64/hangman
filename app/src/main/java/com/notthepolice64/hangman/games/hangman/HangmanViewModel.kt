package com.notthepolice64.hangman.games.hangman

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.notthepolice64.hangman.settings.Ruleset

enum class HangmanPhase { Setup, Handoff, Play }

/**
 * State for a single hangman game. Player 1 sets the word, Player 2 guesses.
 * There are no rounds or scores; "New game" starts again from setup. Nothing is saved.
 */
class HangmanViewModel : ViewModel() {

    var phase by mutableStateOf(HangmanPhase.Setup)
        private set
    var round by mutableStateOf<HangmanRound?>(null)
        private set
    /** Ruleset captured when the game starts, so changing settings mid-game has no effect. */
    var rules by mutableStateOf(Ruleset.CLASSIC)
        private set

    // Setup drafts survive "back to edit" from the hand-off screen.
    var draftSecret by mutableStateOf("")
    var draftHint by mutableStateOf("")

    fun fillRandom(maxChars: Int) {
        WordBank.random(maxChars)?.let {
            draftSecret = it.word
            draftHint = it.hint
        }
    }

    /** Returns false if the draft is not valid for [ruleset]. */
    fun submitSecret(ruleset: Ruleset): Boolean {
        if (SecretRules.validate(draftSecret, ruleset.maxChars) != null) return false
        rules = ruleset
        round = HangmanRound.start(draftSecret, draftHint, ruleset.maxErrors)
        phase = HangmanPhase.Handoff
        return true
    }

    fun backToSetup() {
        round = null
        phase = HangmanPhase.Setup
    }

    fun startGuessing() {
        if (round != null) phase = HangmanPhase.Play
    }

    fun guess(c: Char) {
        val r = round ?: return
        round = r.guess(c)
    }

    /** Throws away the finished game and goes back to an empty setup screen. */
    fun newGame() {
        round = null
        draftSecret = ""
        draftHint = ""
        phase = HangmanPhase.Setup
    }
}
