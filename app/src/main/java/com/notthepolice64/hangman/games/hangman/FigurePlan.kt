package com.notthepolice64.hangman.games.hangman

import com.notthepolice64.hangman.settings.Ruleset

/** Every piece of the drawing, in drawing order. */
enum class FigurePart(val label: String) {
    Base("base"),
    Upright("post"),
    Beam("beam"),
    Rope("rope"),
    Head("head"),
    Torso("body"),
    LeftArm("left arm"),
    RightArm("right arm"),
    LeftLeg("left leg"),
    RightLeg("right leg"),
    Eyes("eyes"),
    Mouth("mouth");

    val isFace: Boolean get() = this == Eyes || this == Mouth
}

/**
 * Which parts are drawn before any miss ([predrawn]) and which parts each miss adds ([steps]).
 * steps.size always equals the ruleset's error limit.
 */
data class FigurePlan(
    val predrawn: Set<FigurePart>,
    val steps: List<List<FigurePart>>,
) {
    /** Parts visible after [errors] misses. A lost game also gets the face. */
    fun visibleParts(errors: Int, lost: Boolean): Set<FigurePart> {
        val shown = predrawn.toMutableSet()
        steps.take(errors.coerceAtLeast(0)).forEach { shown += it }
        if (lost) {
            shown += FigurePart.Eyes
            shown += FigurePart.Mouth
        }
        return shown
    }

    /** Position of [part] inside its own step, used to stagger animations. */
    fun orderInStep(part: FigurePart): Int =
        steps.firstOrNull { part in it }?.indexOf(part) ?: 0

    /** Human-readable "miss 1 → head + body, miss 2 → arms" style summary. */
    fun describe(): String = steps.joinToString("  →  ") { step ->
        step.joinToString(" + ") { it.label }
    }
}

object FigurePlanner {
    private val gallows = listOf(FigurePart.Base, FigurePart.Upright, FigurePart.Beam, FigurePart.Rope)
    private val body = listOf(
        FigurePart.Head, FigurePart.Torso,
        FigurePart.LeftArm, FigurePart.RightArm,
        FigurePart.LeftLeg, FigurePart.RightLeg,
    )

    /** Parts added beyond the six body parts, in the order they are needed as the limit grows. */
    private val extrasByPriority = listOf(
        FigurePart.Rope, FigurePart.Beam, FigurePart.Upright, FigurePart.Base,
        FigurePart.Eyes, FigurePart.Mouth,
    )

    /**
     * - 6 misses (classic): gallows pre-built, one body part per miss.
     * - Fewer than 6: the six body parts are grouped so each miss adds several.
     * - More than 6: the gallows (rope first, then beam, post, base) and finally the face are
     *   drawn by misses too, so a 12-miss game starts from an empty scene.
     */
    fun plan(maxErrors: Int): FigurePlan {
        val n = maxErrors.coerceIn(Ruleset.MIN_ERRORS, Ruleset.MAX_ERRORS)
        if (n <= body.size) {
            return FigurePlan(predrawn = gallows.toSet(), steps = chunkEvenly(body, n))
        }
        val extras = extrasByPriority.take(n - body.size).toSet()
        val ordered = FigurePart.entries.filter { it in body || it in extras }
        return FigurePlan(
            predrawn = gallows.filterNot { it in extras }.toSet(),
            steps = ordered.map { listOf(it) },
        )
    }

    /** Splits [items] into [n] consecutive groups; earlier groups take the remainder. */
    internal fun <T> chunkEvenly(items: List<T>, n: Int): List<List<T>> {
        val base = items.size / n
        val extra = items.size % n
        val out = ArrayList<List<T>>(n)
        var i = 0
        repeat(n) { k ->
            val size = base + if (k < extra) 1 else 0
            out += items.subList(i, i + size)
            i += size
        }
        return out
    }
}
