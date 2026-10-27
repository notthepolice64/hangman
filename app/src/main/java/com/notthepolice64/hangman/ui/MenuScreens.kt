package com.notthepolice64.hangman.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notthepolice64.hangman.core.GameRegistry
import com.notthepolice64.hangman.games.hangman.FigurePlanner
import com.notthepolice64.hangman.games.hangman.HangmanFigure
import com.notthepolice64.hangman.settings.AppSettings
import kotlinx.coroutines.delay

@Composable
fun MainMenuScreen(settings: AppSettings, onNewGame: () -> Unit, onSettings: () -> Unit) {
    val plan = remember { FigurePlanner.plan(6) }
    // Draw the figure piece by piece when the menu opens.
    var drawn by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (drawn < 6) {
            delay(260)
            drawn++
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Panel(Modifier.fillMaxWidth()) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Decorative: the full classic figure, drawn when the menu opens.
                HangmanFigure(
                    plan = plan,
                    errors = drawn,
                    lost = false,
                    won = false,
                    modifier = Modifier.size(150.dp),
                )
            }
            Text(
                "HANGMAN",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, letterSpacing = 4.sp),
                color = Pal.Text,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                softWrap = false,
            )
            Text(
                "Pass & play · 2 players",
                color = Pal.Accent,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(28.dp))
        PrimaryButton("New game", onClick = onNewGame)
        Spacer(Modifier.height(12.dp))
        SecondaryButton("Settings", onClick = onSettings)
        Spacer(Modifier.height(20.dp))
        val r = settings.activeRuleset
        Text(
            "Rules: ${r.name} · ${r.maxErrors} misses · ${r.maxChars} chars",
            color = Pal.Muted,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier
                .padding(top = 4.dp)
                .background(Pal.Panel, RoundedCornerShape(10.dp))
                .clickable(onClick = onSettings)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

/** Only shown once more than one game is registered. */
@Composable
fun GamePickerScreen(onPick: (String) -> Unit, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SmallTextButton("‹ Menu", onBack)
        GameRegistry.games.forEach { g ->
            Panel(
                Modifier
                    .fillMaxWidth()
                    .clickable { onPick(g.id) },
            ) {
                Text(g.title, color = Pal.Text, style = MaterialTheme.typography.titleLarge)
                Text(g.tagline, color = Pal.Muted)
                val p = if (g.players.first == g.players.last) "${g.players.first}" else "${g.players.first}–${g.players.last}"
                Text("$p players", color = Pal.Accent, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
