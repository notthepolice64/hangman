package com.notthepolice64.hangman.games.hangman

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.style.TextDecoration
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

/** Entry point for a hangman session: setup → hand-off → play, repeated with roles swapped. */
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

@Composable
private fun ScoreText(vm: HangmanViewModel) {
    Text("P1 ${vm.player1Score} · ${vm.player2Score} P2", color = Pal.Muted, fontWeight = FontWeight.Bold)
}

// ---------------------------------------------------------------- Setup (word setter)

@Composable
internal fun SetupScreen(vm: HangmanViewModel, ruleset: Ruleset, onExit: () -> Unit) {
    BackHandler(onBack = onExit)
    var show by rememberSaveable { mutableStateOf(false) }
    val error = SecretRules.validate(vm.draftSecret, ruleset.maxChars)
    val normalizedLength = SecretRules.normalize(vm.draftSecret).length

    Column(screenModifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TopRow("Menu", onExit, "Round ${vm.roundNumber}") { ScoreText(vm) }

        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Player ${vm.setterPlayer} · set the word")
            Text(
                "Player ${vm.guesserPlayer}, look away!",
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
                "Pass the phone to Player ${vm.guesserPlayer}",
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
            PrimaryButton("I'm Player ${vm.guesserPlayer} · start", onClick = vm::startGuessing)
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
        TopRow("Quit", { if (round.isOver) onExit() else confirmQuit = true }, "Round ${vm.roundNumber}") {
            MissCounter(round.errors, round.maxErrors)
        }

        round.hint?.let { hint ->
            Panel(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HINT", color = Pal.Gold, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.width(12.dp))
                    Text(hint, color = Pal.Text)
                }
            }
        }

        Panel(
            Modifier
                .fillMaxWidth()
                .weight(1f),
            padding = PaddingValues(12.dp),
        ) {
            HangmanFigure(
                plan = plan,
                errors = round.errors,
                lost = round.isLost,
                won = round.isWon,
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = "Hangman, ${round.errors} of ${round.maxErrors} wrong guesses"
                    },
            )
        }

        Panel(Modifier.fillMaxWidth(), padding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)) {
            WordSlots(round)
            if (round.wrongGuesses.isNotEmpty()) {
                Text(
                    "Missed: " + round.wrongGuesses.joinToString(" "),
                    color = Pal.Wrong,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        if (!showResult) {
            Keyboard(round, enabled = !round.isOver, onKey = vm::guess)
        }
        AnimatedVisibility(
            visible = showResult,
            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 3 },
        ) {
            ResultPanel(vm, round, onExit)
        }
    }

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            containerColor = Color(0xFF141B2E),
            titleContentColor = Pal.Text,
            textContentColor = Pal.Muted,
            title = { Text("Quit this round?") },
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

@Composable
private fun MissCounter(errors: Int, max: Int) {
    val danger = errors > 0 && max - errors <= 1
    Text(
        "Misses $errors/$max",
        color = if (danger) Pal.Wrong else Pal.Muted,
        fontWeight = FontWeight.Bold,
    )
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
        val cellW = minOf(34.dp, maxWidth / maxOf(longest, 9))
        val fontSize = (cellW.value * 0.74f).sp
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(cellW * 0.6f, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                                        .padding(horizontal = 2.dp)
                                        .fillMaxWidth()
                                        .height(2.5.dp)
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

@Composable
private fun Keyboard(round: HangmanRound, enabled: Boolean, onKey: (Char) -> Unit) {
    val haptics = LocalHapticFeedback.current
    Panel(Modifier.fillMaxWidth(), padding = PaddingValues(6.dp)) {
        keyRows.forEachIndexed { i, row ->
            Row(Modifier.fillMaxWidth()) {
                val inset = (10 - row.length) / 2f
                if (inset > 0) Spacer(Modifier.weight(inset))
                row.forEach { c ->
                    val guessed = round.guessed(c)
                    val hit = guessed && c in round.letters
                    val miss = guessed && !hit
                    val shape = RoundedCornerShape(8.dp)
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(3.dp)
                            .height(46.dp)
                            .background(
                                when {
                                    hit -> Pal.Accent
                                    miss -> Color.Transparent
                                    else -> Pal.KeyIdle
                                },
                                shape,
                            )
                            .border(1.dp, if (miss) Pal.Wrong.copy(alpha = 0.45f) else Color.Transparent, shape)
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
                                miss -> Pal.Wrong
                                else -> Pal.Text
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textDecoration = if (miss) TextDecoration.LineThrough else null,
                        )
                    }
                }
                if (inset > 0) Spacer(Modifier.weight(inset))
            }
            if (i < keyRows.lastIndex) Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun ResultPanel(vm: HangmanViewModel, round: HangmanRound, onExit: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        if (round.isWon) {
            SectionLabel("Solved")
            Text(
                "Player ${vm.guesserPlayer} wins!",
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
                "Player ${vm.setterPlayer} wins!",
                color = Pal.Wrong,
                style = MaterialTheme.typography.headlineMedium,
            )
            Text("The answer was “${round.secret}”.", color = Pal.Text)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Score · Player 1: ${vm.player1Score}   Player 2: ${vm.player2Score}",
            color = Pal.Muted,
            style = MaterialTheme.typography.bodySmall,
        )
        Spacer(Modifier.height(14.dp))
        PrimaryButton("Next round · swap roles", onClick = vm::nextRound)
        Spacer(Modifier.height(8.dp))
        SecondaryButton("Main menu", onClick = onExit)
    }
}
