package com.notthepolice64.hangman.games.hangman

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.notthepolice64.hangman.settings.Ruleset

enum class HangmanPhase { Setup, Handoff, Play }

/**
 * State for one pass-and-play hangman session (several rounds). Roles swap each round:
 * odd rounds Player 1 sets the word, even rounds Player 2 does. Nothing is saved to disk.
 */
class HangmanViewModel : ViewModel() {

    var phase by mutableStateOf(HangmanPhase.Setup)
        private set
    var roundNumber by mutableIntStateOf(1)
        private set
    var round by mutableStateOf<HangmanRound?>(null)
        private set
    /** Ruleset captured when the round starts, so changing settings mid-round has no effect. */
    var rules by mutableStateOf(Ruleset.CLASSIC)
        private set

    // Setup drafts survive "back to edit" from the hand-off screen.
    var draftSecret by mutableStateOf("")
    var draftHint by mutableStateOf("")

    var player1Score by mutableIntStateOf(0)
        private set
    var player2Score by mutableIntStateOf(0)
        private set
    private var scored = false

    val setterPlayer: Int get() = if (roundNumber % 2 == 1) 1 else 2
    val guesserPlayer: Int get() = 3 - setterPlayer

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
        val next = r.guess(c)
        if (next === r) return
        round = next
        if (next.isOver && !scored) {
            scored = true
            val winner = if (next.isWon) guesserPlayer else setterPlayer
            if (winner == 1) player1Score++ else player2Score++
        }
    }

    fun nextRound() {
        roundNumber++
        round = null
        draftSecret = ""
        draftHint = ""
        scored = false
        phase = HangmanPhase.Setup
    }
}
