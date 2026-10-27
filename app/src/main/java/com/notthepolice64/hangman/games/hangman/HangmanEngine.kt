package com.notthepolice64.hangman.games.hangman

import java.util.Locale

/** Rules for what the word setter may type. Pure Kotlin so it can be unit tested. */
object SecretRules {
    const val MAX_HINT_CHARS = 80

    /** Characters that are allowed but never guessed: they are shown from the start. */
    private val revealedExtras = setOf(' ', '\'', '-', '.', ',', '!', '?', '&', ':')

    fun isGuessable(c: Char): Boolean = c in 'A'..'Z'

    fun isAllowed(c: Char): Boolean = isGuessable(c) || c in '0'..'9' || c in revealedExtras

    /** Trims, collapses runs of whitespace, maps curly apostrophes, and upper-cases. */
    fun normalize(raw: String): String =
        raw.trim()
            .replace(Regex("\\s+"), " ")
            .replace('’', '\'')
            .replace('‘', '\'')
            .uppercase(Locale.ROOT)

    fun validate(raw: String, maxChars: Int): SecretError? {
        val s = normalize(raw)
        if (s.isEmpty()) return SecretError.Empty
        val bad = s.filterNot(::isAllowed).toSet()
        if (bad.isNotEmpty()) return SecretError.InvalidChars(bad.sorted().joinToString(" "))
        if (s.length > maxChars) return SecretError.TooLong(s.length, maxChars)
        if (s.none(::isGuessable)) return SecretError.NoLetters
        return null
    }
}

sealed interface SecretError {
    val message: String

    data object Empty : SecretError {
        override val message = "Enter a word or phrase."
    }

    data object NoLetters : SecretError {
        override val message = "It needs at least one letter A–Z."
    }

    data class TooLong(val length: Int, val limit: Int) : SecretError {
        override val message = "Too long: $length characters (this ruleset allows $limit)."
    }

    data class InvalidChars(val chars: String) : SecretError {
        override val message = "Not allowed: $chars. Use A–Z, digits, spaces and ' - . , ! ? & :"
    }
}

/** One cell of the word display. */
data class Cell(val char: Char, val guessable: Boolean, val revealed: Boolean)

/**
 * Immutable state of one hangman round.
 * [guesses] is kept in the order the letters were tried.
 */
data class HangmanRound(
    val secret: String,
    val hint: String?,
    val maxErrors: Int,
    val guesses: List<Char> = emptyList(),
) {
    init {
        require(secret.isNotEmpty())
        require(maxErrors >= 1)
    }

    val letters: Set<Char> get() = secret.filter(SecretRules::isGuessable).toSet()

    val wrongGuesses: List<Char> get() = guesses.filter { it !in letters }

    val errors: Int get() = wrongGuesses.size

    val isWon: Boolean get() = letters.all { it in guesses }

    val isLost: Boolean get() = !isWon && errors >= maxErrors

    val isOver: Boolean get() = isWon || isLost

    fun guessed(c: Char): Boolean = c in guesses

    /** Returns the new round state; ignores repeats, non-letters, and guesses after the end. */
    fun guess(raw: Char): HangmanRound {
        val c = raw.uppercaseChar()
        if (isOver || !SecretRules.isGuessable(c) || c in guesses) return this
        return copy(guesses = guesses + c)
    }

    /** Cells for display; when [revealAll] is true unguessed letters are shown too. */
    fun cells(revealAll: Boolean = false): List<Cell> = secret.map { ch ->
        val g = SecretRules.isGuessable(ch)
        Cell(ch, g, revealed = !g || revealAll || ch in guesses)
    }

    companion object {
        fun start(rawSecret: String, rawHint: String?, maxErrors: Int): HangmanRound =
            HangmanRound(
                secret = SecretRules.normalize(rawSecret),
                hint = rawHint?.trim()?.take(SecretRules.MAX_HINT_CHARS)?.ifBlank { null },
                maxErrors = maxErrors,
            )
    }
}
