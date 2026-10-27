package com.notthepolice64.hangman.games.hangman

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.notthepolice64.hangman.settings.AppSettings
import com.notthepolice64.hangman.settings.Ruleset
import com.notthepolice64.hangman.ui.Pal
import com.notthepolice64.hangman.ui.Panel
import com.notthepolice64.hangman.ui.PrimaryButton
import com.notthepolice64.hangman.ui.SecondaryButton
import com.notthepolice64.hangman.ui.SectionLabel
import com.notthepolice64.hangman.ui.SlotTextStyle
import com.notthepolice64.hangman.ui.SmallTextButton
import com.notthepolice64.hangman.ui.fieldColors
import kotlinx.coroutines.delay

/** Entry point for one hangman game: setup → hand-off → play. "New game" starts again from setup. */
@Composable
fun HangmanFlow(settings: AppSettings, sessionKey: Int, onExit: () -> Unit) {
    val vm: HangmanViewModel = viewModel(key = "hangman-$sessionKey")
    Crossfade(targetState = vm.phase, animationSpec = tween(350), label = "phase") { phase ->
        when (phase) {
            HangmanPhase.Setup -> SetupScreen(vm, settings.activeRuleset, onExit)
            HangmanPhase.Handoff -> HandoffScreen(vm)
            HangmanPhase.Play -> PlayScreen(vm, onExit)
        }
    }
}

private val screenModifier = Modifier
    .fillMaxSize()
    .systemBarsPadding()
    .imePadding()
    .padding(horizontal = 16.dp, vertical = 8.dp)

@Composable
private fun TopRow(
    leftLabel: String,
    onLeft: () -> Unit,
    center: String,
    right: @Composable RowScope.() -> Unit = {},
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Pal.Panel, RoundedCornerShape(14.dp))
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallTextButton("‹ $leftLabel", onLeft)
        Text(
            center,
            color = Pal.Text,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
        )
        Row(Modifier.padding(end = 12.dp), verticalAlignment = Alignment.CenterVertically, content = right)
    }
}

// ---------------------------------------------------------------- Setup (word setter)

@Composable
internal fun SetupScreen(vm: HangmanViewModel, ruleset: Ruleset, onExit: () -> Unit) {
    BackHandler(onBack = onExit)
    var show by rememberSaveable { mutableStateOf(false) }
    val error = SecretRules.validate(vm.draftSecret, ruleset.maxChars)
    val normalizedLength = SecretRules.normalize(vm.draftSecret).length

    Column(screenModifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TopRow("Menu", onExit, "New game")

        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Player 1 · set the word")
            Text(
                "Player 2, look away!",
                color = Pal.Gold,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = vm.draftSecret,
                onValueChange = { vm.draftSecret = it.take(Ruleset.MAX_CHARS + 20) },
                label = { Text("Word or phrase") },
                singleLine = true,
                isError = vm.draftSecret.isNotBlank() && error != null,
                visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    autoCorrectEnabled = false,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next,
                ),
                trailingIcon = {
                    SmallTextButton(if (show) "HIDE" else "SHOW", { show = !show }, color = Pal.Muted)
                },
                supportingText = {
                    val msg = if (vm.draftSecret.isNotBlank() && error != null) error.message
                    else "$normalizedLength / ${ruleset.maxChars} characters"
                    Text(msg)
                },
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = vm.draftHint,
                onValueChange = { vm.draftHint = it.take(SecretRules.MAX_HINT_CHARS) },
                label = { Text("Hint (optional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                supportingText = { Text("${vm.draftHint.length} / ${SecretRules.MAX_HINT_CHARS}") },
                colors = fieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                SmallTextButton(
                    "Random word",
                    { vm.fillRandom(ruleset.maxChars); show = false },
                    enabled = WordBank.random(ruleset.maxChars) != null,
                )
                Spacer(Modifier.weight(1f))
            }
        }

        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Rules · ${ruleset.name}", color = Pal.Muted)
            Text(
                "${ruleset.maxErrors} wrong guesses allowed · up to ${ruleset.maxChars} characters",
                color = Pal.Text,
            )
            Text(
                "Change rules in Settings. Spaces and punctuation are shown to the guesser.",
                color = Pal.Muted,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        PrimaryButton(
            "Ready · pass the phone",
            onClick = { if (vm.submitSecret(ruleset)) show = false },
            enabled = error == null,
        )
        Spacer(Modifier.height(8.dp))
    }
}

// ---------------------------------------------------------------- Hand-off

@Composable
internal fun HandoffScreen(vm: HangmanViewModel) {
    BackHandler { vm.backToSetup() }
    val round = vm.round ?: return
    Box(screenModifier, contentAlignment = Alignment.Center) {
        Panel(Modifier.fillMaxWidth(), padding = PaddingValues(24.dp)) {
            SectionLabel("Hand off")
            Text(
                "Pass the phone to Player 2",
                color = Pal.Text,
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                buildString {
                    append("${round.letters.size} different letters to find. ")
                    append("${round.maxErrors} wrong guesses allowed.")
                    if (round.hint != null) append(" There's a hint.")
                },
                color = Pal.Muted,
            )
            Spacer(Modifier.height(24.dp))
            PrimaryButton("I'm Player 2 · start", onClick = vm::startGuessing)
            Spacer(Modifier.height(10.dp))
            SecondaryButton("Back · edit word", onClick = vm::backToSetup)
        }
    }
}

// ---------------------------------------------------------------- Play (guesser)

@Composable
internal fun PlayScreen(vm: HangmanViewModel, onExit: () -> Unit) {
    val round = vm.round ?: return
    val plan = remember(round.maxErrors) { FigurePlanner.plan(round.maxErrors) }
    var confirmQuit by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(round.isOver) }

    LaunchedEffect(round.isOver) {
        if (round.isOver) {
            delay(1300) // let the last limb / reveal animation play first
            showResult = true
        }
    }

    BackHandler { if (round.isOver) onExit() else confirmQuit = true }

    Column(screenModifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TopRow("Quit", { if (round.isOver) onExit() else confirmQuit = true }, "Hangman")

        StatusPanel(round, plan)

        // The word gets all the space the figure no longer uses.
        Panel(
            Modifier
                .fillMaxWidth()
                .weight(1f),
            padding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        ) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val boxHeight = maxHeight
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = boxHeight),
                    verticalArrangement = Arrangement.Center,
                ) {
                    WordSlots(round)
                }
            }
        }

        if (!showResult) {
            Keyboard(round, enabled = !round.isOver, onKey = vm::guess)
        }
        AnimatedVisibility(
            visible = showResult,
            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 3 },
        ) {
            ResultPanel(round, onNewGame = vm::newGame, onExit = onExit)
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            containerColor = Color(0xFF141B2E),
            titleContentColor = Pal.Text,
            textContentColor = Pal.Muted,
            title = { Text("Quit this game?") },
            text = { Text("The word will be lost and you'll return to the main menu.") },
            confirmButton = {
                SmallTextButton("Quit", { confirmQuit = false; onExit() }, color = Pal.Wrong)
            },
            dismissButton = {
                SmallTextButton("Keep playing", { confirmQuit = false })
            },
        )
    }
}

/** Compact strip: small animated figure on the left; miss count and hint on the right. */
@Composable
private fun StatusPanel(round: HangmanRound, plan: FigurePlan) {
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HangmanFigure(
                plan = plan,
                errors = round.errors,
                lost = round.isLost,
                won = round.isWon,
                modifier = Modifier
                    .size(96.dp)
                    .semantics {
                        contentDescription = "Hangman, ${round.errors} of ${round.maxErrors} wrong guesses"
                    },
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                val left = round.maxErrors - round.errors
                val danger = round.errors > 0 && left <= 1
                Text(
                    "Misses ${round.errors} / ${round.maxErrors}",
                    color = if (danger) Pal.Wrong else Pal.Text,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
                round.hint?.let { hint ->
                    Spacer(Modifier.height(6.dp))
                    Row {
                        Text("HINT", color = Pal.Gold, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.width(8.dp))
                        Text(hint, color = Pal.Text, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordSlots(round: HangmanRound) {
    val cells = round.cells(revealAll = round.isLost)
    // Split into words so a word never breaks across lines.
    val words = remember(cells) {
        val out = mutableListOf<MutableList<Cell>>(mutableListOf())
        for (c in cells) {
            if (c.char == ' ') {
                out.add(mutableListOf())
            } else {
                out.last().add(c)
            }
        }
        out.filter { it.isNotEmpty() }
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val longest = words.maxOfOrNull { it.size } ?: 1
        val cellW = minOf(48.dp, maxWidth / maxOf(longest, 7))
        val fontSize = (cellW.value * 0.78f).sp
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(cellW * 0.6f, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            words.forEach { word ->
                Row {
                    word.forEach { cell ->
                        val missedAtEnd = round.isLost && cell.guessable && !round.guessed(cell.char)
                        val color = when {
                            !cell.guessable -> Pal.Muted
                            missedAtEnd -> Pal.Wrong
                            else -> Pal.Text
                        }
                        val appear by animateFloatAsState(if (cell.revealed) 1f else 0f, tween(250), label = "reveal")
                        Column(
                            Modifier.width(cellW),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                if (cell.revealed) cell.char.toString() else " ",
                                color = color,
                                fontSize = fontSize,
                                style = SlotTextStyle,
                                modifier = Modifier.alpha(appear),
                            )
                            if (cell.guessable) {
                                Box(
                                    Modifier
                                        .padding(horizontal = 3.dp)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                        .background(if (missedAtEnd) Pal.Wrong else Pal.Text.copy(alpha = 0.85f))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val keyRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

/**
 * Large on-screen keyboard with no panel behind it. Each key carries its own dark fill so
 * the letter keeps the same contrast as text on panels, whatever the wallpaper shows.
 */
@Composable
private fun Keyboard(round: HangmanRound, enabled: Boolean, onKey: (Char) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        keyRows.forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                val inset = (10 - row.length) / 2f
                if (inset > 0) Spacer(Modifier.weight(inset))
                row.forEach { c ->
                    val guessed = round.guessed(c)
                    val hit = guessed && c in round.letters
                    val miss = guessed && !hit
                    val shape = RoundedCornerShape(10.dp)
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .height(66.dp)
                            .background(if (hit) Pal.Accent else Pal.Panel, shape)
                            .border(
                                1.dp,
                                if (hit) Color.Transparent else Pal.PanelBorder,
                                shape,
                            )
                            .clickable(enabled = enabled && !guessed) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onKey(c)
                            }
                            .semantics {
                                contentDescription = when {
                                    hit -> "$c, correct"
                                    miss -> "$c, wrong"
                                    else -> "Guess $c"
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            c.toString(),
                            color = when {
                                hit -> Pal.Ink
                                miss -> Pal.Muted
                                else -> Pal.Text
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                        )
                        if (miss) {
                            // Wrong guess: the letter is crossed out with an X and the key is disabled.
                            Canvas(Modifier.matchParentSize()) {
                                val inset = size.minDimension * 0.18f
                                val w = 3.dp.toPx()
                                drawLine(
                                    Pal.Wrong,
                                    Offset(inset, inset),
                                    Offset(size.width - inset, size.height - inset),
                                    w,
                                    StrokeCap.Round,
                                )
                                drawLine(
                                    Pal.Wrong,
                                    Offset(size.width - inset, inset),
                                    Offset(inset, size.height - inset),
                                    w,
                                    StrokeCap.Round,
                                )
                            }
                        }
                    }
                }
                if (inset > 0) Spacer(Modifier.weight(inset))
            }
        }
    }
}

@Composable
private fun ResultPanel(round: HangmanRound, onNewGame: () -> Unit, onExit: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        if (round.isWon) {
            SectionLabel("Solved")
            Text(
                "Player 2 wins!",
                color = Pal.Accent,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                "Solved with ${round.errors} of ${round.maxErrors} wrong guesses used.",
                color = Pal.Muted,
            )
        } else {
            SectionLabel("Hanged", color = Pal.Wrong)
            Text(
                "Player 1 wins!",
                color = Pal.Wrong,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text("The answer was “${round.secret}”.", color = Pal.Text)
        }
        Spacer(Modifier.height(14.dp))
        PrimaryButton("New game", onClick = onNewGame)
        Spacer(Modifier.height(8.dp))
        SecondaryButton("Main menu", onClick = onExit)
    }
}
