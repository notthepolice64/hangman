package com.notthepolice64.hangman.games.hangman

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * The gallows and stick figure. Each part "draws itself" when it appears: lines grow from
 * their start point and the head is traced as a circle. On a loss the figure turns red,
 * gets X eyes and a frown, and sways from the rope; on a win it hops.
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

    // End-of-round motion: sway on a loss, hop on a win. Only runs while needed.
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
    val hop = remember(plan) { Animatable(0f) }
    LaunchedEffect(won) {
        if (won) {
            hop.animateTo(1f, infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Restart))
        } else {
            hop.snapTo(0f)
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

        // Everything hanging from the rope swings (loss) or hops (win) around the rope top.
        val pivot = p(0.70f, 0.05f)
        val angle = swing.value * 7f
        val lift = -side * 0.05f * sin(hop.value * PI).toFloat()
        val bodyColor = if (lost) lostColor else figureColor

        rotate(degrees = angle, pivot = pivot) {
            drawPolyline(listOf(p(0.70f, 0.05f), p(0.70f, 0.19f)), prog(FigurePart.Rope), gallowsColor, stroke)
            translate(top = lift) {
                val headC = p(0.70f, 0.27f)
                val headR = side * 0.08f
                val head = prog(FigurePart.Head)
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
                drawPolyline(listOf(p(0.70f, 0.35f), p(0.70f, 0.62f)), prog(FigurePart.Torso), bodyColor, stroke)
                drawPolyline(listOf(p(0.70f, 0.41f), p(0.57f, 0.53f)), prog(FigurePart.LeftArm), bodyColor, stroke)
                drawPolyline(listOf(p(0.70f, 0.41f), p(0.83f, 0.53f)), prog(FigurePart.RightArm), bodyColor, stroke)
                drawPolyline(listOf(p(0.70f, 0.62f), p(0.59f, 0.81f)), prog(FigurePart.LeftLeg), bodyColor, stroke)
                drawPolyline(listOf(p(0.70f, 0.62f), p(0.81f, 0.81f)), prog(FigurePart.RightLeg), bodyColor, stroke)

                // X eyes: two crosses, drawn one stroke at a time.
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
                // Frown
                val mouth = prog(FigurePart.Mouth)
                if (mouth > 0f) {
                    val pts = (0..8).map { k ->
                        val t = k / 8f
                        val a = PI * (1.15 + 0.7 * t) // arc across the top of a small circle
                        val c = p(0.70f, 0.335f)
                        Offset(c.x + (cos(a) * side * 0.04f).toFloat(), c.y + (sin(a) * side * 0.03f).toFloat())
                    }
                    drawPolyline(pts, mouth, bodyColor, stroke * 0.6f)
                }
            }
        }
    }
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
