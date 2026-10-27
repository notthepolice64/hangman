package com.notthepolice64.hangman.games.hangman

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import com.notthepolice64.hangman.ui.Pal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * The gallows and stick figure. Each part "draws itself" when it appears: lines grow from
 * their start point and the head is traced as a circle. On a loss the figure turns red,
 * gets X eyes and a frown, and sways from the rope. On a win it drops out of the noose,
 * grows any missing limbs, smiles, and dances.
 */
@Composable
fun HangmanFigure(
    plan: FigurePlan,
    errors: Int,
    lost: Boolean,
    won: Boolean,
    modifier: Modifier = Modifier,
    gallowsColor: Color = Pal.Muted,
    figureColor: Color = Pal.Accent,
    lostColor: Color = Pal.Wrong,
) {
    val visible = remember(plan, errors, lost) { plan.visibleParts(errors, lost) }

    // One animation per part. Parts already visible when this composable first appears
    // start fully drawn (no replay when returning to the screen).
    val progress: Map<FigurePart, Animatable<Float, AnimationVector1D>> = FigurePart.entries.associateWith { part ->
        key(part) { remember(plan) { Animatable(if (part in visible) 1f else 0f) } }
    }
    FigurePart.entries.forEach { part ->
        val shown = part in visible
        LaunchedEffect(plan, part, shown) {
            val anim = progress.getValue(part)
            if (!shown) {
                anim.snapTo(0f)
            } else if (anim.value < 1f) {
                delay(plan.orderInStep(part) * 280L + if (part.isFace) 450L else 0L)
                anim.animateTo(1f, tween(durationMs(part), easing = FastOutSlowInEasing))
            }
        }
    }

    // Loss: sway from the rope. Only runs while needed.
    val swing = remember(plan) { Animatable(0f) }
    LaunchedEffect(lost) {
        if (lost) {
            delay(500)
            swing.animateTo(-1f, tween(700, easing = FastOutSlowInEasing))
            swing.animateTo(1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse))
        } else {
            swing.snapTo(0f)
        }
    }
    // Win: drop out of the noose → grow any missing limbs (and a smile) → dance forever.
    val winDrop = remember(plan) { Animatable(0f) }
    val winGrow = remember(plan) { Animatable(0f) }
    val danceAmp = remember(plan) { Animatable(0f) }
    val dance = remember(plan) { Animatable(0f) }
    LaunchedEffect(won) {
        if (won) {
            delay(250)
            winDrop.animateTo(1f, tween(650, easing = BounceOutEasing))
            winGrow.animateTo(1f, tween(1000, easing = LinearEasing))
            launch { danceAmp.animateTo(1f, tween(350)) }
            dance.animateTo(1f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart))
        } else {
            winDrop.snapTo(0f)
            winGrow.snapTo(0f)
            danceAmp.snapTo(0f)
            dance.snapTo(0f)
        }
    }

    Canvas(modifier) {
        val side = min(size.width, size.height)
        val origin = Offset((size.width - side) / 2f, (size.height - side) / 2f)
        val stroke = side * 0.028f
        fun p(x: Float, y: Float) = Offset(origin.x + x * side, origin.y + y * side)
        fun prog(part: FigurePart) = progress.getValue(part).value

        // Gallows (never moves)
        drawPolyline(listOf(p(0.12f, 0.95f), p(0.64f, 0.95f)), prog(FigurePart.Base), gallowsColor, stroke)
        drawPolyline(listOf(p(0.26f, 0.95f), p(0.26f, 0.05f)), prog(FigurePart.Upright), gallowsColor, stroke)
        drawPolyline(
            listOf(p(0.26f, 0.05f), p(0.70f, 0.05f)),
            (prog(FigurePart.Beam) * 1.35f).coerceAtMost(1f), gallowsColor, stroke,
        )
        // Diagonal brace finishes after the beam itself.
        drawPolyline(
            listOf(p(0.26f, 0.19f), p(0.40f, 0.05f)),
            ((prog(FigurePart.Beam) - 0.74f) / 0.26f).coerceIn(0f, 1f), gallowsColor, stroke,
        )

        // Loss: everything hanging from the rope swings around the rope top.
        val pivot = p(0.70f, 0.05f)
        val angle = swing.value * 7f
        val bodyColor = if (lost) lostColor else figureColor

        rotate(degrees = angle, pivot = pivot) {
            drawPolyline(listOf(p(0.70f, 0.05f), p(0.70f, 0.19f)), prog(FigurePart.Rope), gallowsColor, stroke)
        }

        // Win: grown limbs, drop height, and the dance pose.
        val grow = winGrow.value
        fun bodyProg(part: FigurePart): Float {
            val i = BODY_ORDER.indexOf(part)
            return if (won && i >= 0) max(prog(part), (grow * BODY_ORDER.size - i).coerceIn(0f, 1f)) else prog(part)
        }
        val amp = danceAmp.value
        val beat = sin(dance.value * 2.0 * PI).toFloat() // -1..1, one full dance step per cycle
        val dropY = side * 0.14f * winDrop.value // feet land on the ground line
        val bob = side * 0.035f * amp * abs(beat) // little bounce on every beat
        val lean = 7f * amp * beat
        val armL = amp * (beat + 1f) / 2f // 0 = down, 1 = raised
        val armR = amp * (1f - beat) / 2f
        val kickL = amp * max(0f, beat)
        val kickR = amp * max(0f, -beat)

        rotate(degrees = angle, pivot = pivot) {
            translate(top = dropY - bob) {
                rotate(degrees = lean, pivot = p(0.70f, 0.81f)) {
                    val headC = p(0.70f, 0.27f)
                    val headR = side * 0.08f
                    val head = bodyProg(FigurePart.Head)
                    if (head > 0f) {
                        drawArc(
                            color = bodyColor,
                            startAngle = -90f,
                            sweepAngle = 360f * head,
                            useCenter = false,
                            topLeft = Offset(headC.x - headR, headC.y - headR),
                            size = Size(headR * 2, headR * 2),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                    }
                    val shoulder = p(0.70f, 0.41f)
                    val hip = p(0.70f, 0.62f)
                    drawPolyline(listOf(p(0.70f, 0.35f), hip), bodyProg(FigurePart.Torso), bodyColor, stroke)
                    drawPolyline(
                        listOf(shoulder, lerp(p(0.57f, 0.53f), p(0.55f, 0.29f), armL)),
                        bodyProg(FigurePart.LeftArm), bodyColor, stroke,
                    )
                    drawPolyline(
                        listOf(shoulder, lerp(p(0.83f, 0.53f), p(0.85f, 0.29f), armR)),
                        bodyProg(FigurePart.RightArm), bodyColor, stroke,
                    )
                    drawPolyline(
                        listOf(hip, lerp(p(0.59f, 0.81f), p(0.55f, 0.73f), kickL)),
                        bodyProg(FigurePart.LeftLeg), bodyColor, stroke,
                    )
                    drawPolyline(
                        listOf(hip, lerp(p(0.81f, 0.81f), p(0.85f, 0.73f), kickR)),
                        bodyProg(FigurePart.RightLeg), bodyColor, stroke,
                    )

                    // X eyes: two crosses, drawn one stroke at a time (loss only).
                    val eyes = prog(FigurePart.Eyes)
                    if (eyes > 0f) {
                        val e = 0.018f
                        val strokes = listOf(
                            listOf(p(0.67f - e, 0.255f - e), p(0.67f + e, 0.255f + e)),
                            listOf(p(0.67f + e, 0.255f - e), p(0.67f - e, 0.255f + e)),
                            listOf(p(0.73f - e, 0.255f - e), p(0.73f + e, 0.255f + e)),
                            listOf(p(0.73f + e, 0.255f - e), p(0.73f - e, 0.255f + e)),
                        )
                        strokes.forEachIndexed { i, seg ->
                            val local = (eyes * strokes.size - i).coerceIn(0f, 1f)
                            drawPolyline(seg, local, bodyColor, stroke * 0.6f)
                        }
                    }
                    // Frown (loss only)
                    val mouth = prog(FigurePart.Mouth)
                    if (mouth > 0f) {
                        val c = p(0.70f, 0.335f)
                        drawPolyline(arcPoints(c, side * 0.04f, side * 0.03f, 1.15, 1.85), mouth, bodyColor, stroke * 0.6f)
                    }
                    // Happy face once all limbs have grown (win only)
                    val happy = if (won) ((grow - 0.85f) / 0.15f).coerceIn(0f, 1f) else 0f
                    if (happy > 0f) {
                        drawCircle(bodyColor, radius = stroke * 0.45f * happy, center = p(0.67f, 0.255f))
                        drawCircle(bodyColor, radius = stroke * 0.45f * happy, center = p(0.73f, 0.255f))
                        val c = p(0.70f, 0.275f)
                        drawPolyline(arcPoints(c, side * 0.035f, side * 0.03f, 0.15, 0.85), happy, bodyColor, stroke * 0.6f)
                    }
                }
            }
        }
    }
}

private val BODY_ORDER = listOf(
    FigurePart.Head, FigurePart.Torso,
    FigurePart.LeftArm, FigurePart.RightArm,
    FigurePart.LeftLeg, FigurePart.RightLeg,
)

/** Drop that lands with a couple of small bounces. */
private val BounceOutEasing = Easing { t ->
    val n = 7.5625f
    val d = 2.75f
    when {
        t < 1f / d -> n * t * t
        t < 2f / d -> { val x = t - 1.5f / d; n * x * x + 0.75f }
        t < 2.5f / d -> { val x = t - 2.25f / d; n * x * x + 0.9375f }
        else -> { val x = t - 2.625f / d; n * x * x + 0.984375f }
    }
}

private fun lerp(a: Offset, b: Offset, t: Float) = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)

/** Points on an elliptical arc; angles are fractions of PI, y grows downward. */
private fun arcPoints(c: Offset, rx: Float, ry: Float, fromPi: Double, toPi: Double): List<Offset> =
    (0..8).map { k ->
        val a = PI * (fromPi + (toPi - fromPi) * k / 8.0)
        Offset(c.x + (cos(a) * rx).toFloat(), c.y + (sin(a) * ry).toFloat())
    }

private fun durationMs(part: FigurePart): Int = when (part) {
    FigurePart.Head -> 520
    FigurePart.Beam -> 650
    FigurePart.Upright -> 550
    FigurePart.Eyes -> 500
    else -> 380
}

/** Draws the first [fraction] (0..1, by length) of a polyline. */
private fun DrawScope.drawPolyline(points: List<Offset>, fraction: Float, color: Color, width: Float) {
    if (fraction <= 0f || points.size < 2) return
    val lengths = points.zipWithNext { a, b -> hypot(b.x - a.x, b.y - a.y) }
    var remaining = lengths.sum() * fraction.coerceAtMost(1f)
    for (i in lengths.indices) {
        if (remaining <= 0f) break
        val a = points[i]
        val b = points[i + 1]
        val len = lengths[i]
        val t = if (len == 0f) 1f else (remaining / len).coerceAtMost(1f)
        drawLine(color, a, Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t), width, StrokeCap.Round)
        remaining -= len
    }
}
