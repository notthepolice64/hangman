package com.notthepolice64.hangman.games.hangman

import com.notthepolice64.hangman.settings.Ruleset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class HangmanLogicTest {

    @Test
    fun normalizeCollapsesSpacesAndUppercases() {
        assertEquals("ROCK 'N' ROLL", SecretRules.normalize("  rock   ’n’  roll "))
    }

    @Test
    fun validateRules() {
        assertNull(SecretRules.validate("Hello world", 30))
        assertEquals(SecretError.Empty, SecretRules.validate("   ", 30))
        assertEquals(SecretError.NoLetters, SecretRules.validate("123 - 4", 30))
        assertEquals(SecretError.TooLong(11, 10), SecretRules.validate("hello world", 10))
        assertTrue(SecretRules.validate("café", 30) is SecretError.InvalidChars)
    }

    @Test
    fun guessingWinsWhenAllLettersFound() {
        var r = HangmanRound.start("Go go!", null, 6)
        assertEquals(setOf('G', 'O'), r.letters)
        r = r.guess('g')
        assertFalse(r.isOver)
        r = r.guess('O')
        assertTrue(r.isWon)
        assertEquals(0, r.errors)
        // Guesses after the end are ignored.
        assertSame(r, r.guess('Z'))
    }

    @Test
    fun guessingLosesAtErrorLimit() {
        var r = HangmanRound.start("ab", "  ", 2)
        assertNull(r.hint)
        r = r.guess('x').guess('x') // repeat ignored
        assertEquals(1, r.errors)
        r = r.guess('y')
        assertTrue(r.isLost)
        assertEquals(listOf('X', 'Y'), r.wrongGuesses)
    }

    @Test
    fun punctuationAndSpacesAreRevealedFromStart() {
        val cells = HangmanRound.start("a-b c", null, 6).cells()
        assertEquals(listOf(false, true, false, true, false), cells.map { it.revealed })
    }

    @Test
    fun classicPlanIsSixBodyPartsOnBuiltGallows() {
        val p = FigurePlanner.plan(Ruleset.CLASSIC.maxErrors)
        assertEquals(6, p.steps.size)
        assertEquals(
            setOf(FigurePart.Base, FigurePart.Upright, FigurePart.Beam, FigurePart.Rope),
            p.predrawn,
        )
        assertTrue(p.steps.all { it.size == 1 })
        assertEquals(FigurePart.Head, p.steps.first().single())
    }

    @Test
    fun everyLimitHasOneStepPerError() {
        for (n in Ruleset.MIN_ERRORS..Ruleset.MAX_ERRORS) {
            val p = FigurePlanner.plan(n)
            assertEquals("limit $n", n, p.steps.size)
            assertTrue("limit $n has empty step", p.steps.all { it.isNotEmpty() })
            // All six body parts are always drawn by the final miss.
            val all = p.visibleParts(n, lost = false)
            assertTrue(all.containsAll(FigurePart.entries.filter { !it.isFace }))
        }
    }

    @Test
    fun threeErrorPlanGroupsPairs() {
        val p = FigurePlanner.plan(3)
        assertEquals(
            listOf(
                listOf(FigurePart.Head, FigurePart.Torso),
                listOf(FigurePart.LeftArm, FigurePart.RightArm),
                listOf(FigurePart.LeftLeg, FigurePart.RightLeg),
            ),
            p.steps,
        )
    }

    @Test
    fun twelveErrorPlanStartsEmpty() {
        val p = FigurePlanner.plan(12)
        assertTrue(p.predrawn.isEmpty())
        assertEquals(FigurePart.entries.map { listOf(it) }, p.steps)
    }
}
