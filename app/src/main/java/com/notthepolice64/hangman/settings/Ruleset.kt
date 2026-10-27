package com.notthepolice64.hangman.settings

/**
 * A hangman ruleset.
 *
 * @param maxChars  longest word/phrase the setter may enter (spaces and punctuation count).
 * @param maxErrors wrong guesses allowed; the guesser loses on reaching this number.
 */
data class Ruleset(
    val id: String,
    val name: String,
    val maxChars: Int,
    val maxErrors: Int,
    val builtIn: Boolean = false,
) {
    companion object {
        const val MIN_CHARS = 3
        const val MAX_CHARS = 60
        const val MIN_ERRORS = 1
        const val MAX_ERRORS = 12

        /**
         * Conventional hangman: the gallows is already standing and each miss adds one of
         * six body parts (head, body, two arms, two legs). The sixth miss loses.
         */
        val CLASSIC = Ruleset(
            id = "classic",
            name = "Classic",
            maxChars = 30,
            maxErrors = 6,
            builtIn = true,
        )
    }
}
