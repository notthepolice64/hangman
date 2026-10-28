package com.notthepolice64.hangman.ui

import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notthepolice64.hangman.games.hangman.FigurePlanner
import com.notthepolice64.hangman.settings.AppSettings
import com.notthepolice64.hangman.settings.Ruleset
import com.notthepolice64.hangman.settings.SettingsRepository
import com.notthepolice64.hangman.settings.Wallpaper
import com.notthepolice64.hangman.settings.Wallpapers
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(settings: AppSettings, repo: SettingsRepository, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    // null = closed; "" = new ruleset; otherwise the id being edited.
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var deletingId by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(Pal.Panel, RoundedCornerShape(14.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallTextButton("‹ Menu", onBack)
            Text("Settings", color = Pal.Text, fontWeight = FontWeight.Bold)
        }

        // ------------------------------------------------ Rulesets
        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Rulesets")
            Text(
                "Tap a ruleset to use it. It applies to the next game.",
                color = Pal.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            settings.rulesets.forEach { r ->
                RulesetRow(
                    ruleset = r,
                    selected = r.id == settings.activeRulesetId,
                    onSelect = { repo.setActiveRuleset(r.id) },
                    onEdit = { editingId = r.id },
                    onDelete = { deletingId = r.id },
                )
            }
            Spacer(Modifier.height(10.dp))
            val editing = editingId
            if (editing == null) {
                SecondaryButton("+ New ruleset", onClick = { editingId = "" })
            } else {
                // The editor opens inline (not in a pop-up) right under the list.
                key(editing) {
                    val existing = settings.rulesets.firstOrNull { it.id == editing && !it.builtIn }
                    RulesetEditorPanel(
                        initial = existing,
                        defaultName = nextCustomName(settings.rulesets),
                        onCancel = { editingId = null },
                        onSave = { name, chars, errors ->
                            val savedId = repo.saveRuleset(name, chars, errors, existing?.id)
                            repo.setActiveRuleset(savedId)
                            editingId = null
                        },
                    )
                }
            }
        }

        // ------------------------------------------------ Background
        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Background")
            Text(
                "Text always sits on dark panels, so every background stays readable.",
                color = Pal.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
            Wallpapers.all.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { wp ->
                        WallpaperTile(
                            wp = wp,
                            selected = wp.id == settings.wallpaperId,
                            onClick = { repo.setWallpaper(wp.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
    }

    deletingId?.let { id ->
        val r = settings.rulesets.firstOrNull { it.id == id }
        if (r != null) {
            AlertDialog(
                onDismissRequest = { deletingId = null },
                containerColor = Color(0xFF141B2E),
                titleContentColor = Pal.Text,
                textContentColor = Pal.Muted,
                title = { Text("Delete “${r.name}”?") },
                text = { Text("This can't be undone. If it's selected, Classic is used instead.") },
                confirmButton = {
                    SmallTextButton("Delete", { repo.deleteRuleset(id); deletingId = null }, color = Pal.Wrong)
                },
                dismissButton = { SmallTextButton("Cancel", { deletingId = null }) },
            )
        }
    }
}

@Composable
private fun WallpaperTile(wp: Wallpaper, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(14.dp)
    val thumb by rememberSampledImage(wp.resId, sampleSize = 4)
    Column(
        modifier
            .clip(shape)
            .border(if (selected) 3.dp else 1.dp, if (selected) Pal.Accent else Pal.Muted.copy(alpha = 0.35f), shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = "${wp.name} background" + if (selected) ", selected" else "" },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(0.75f)
                .background(Pal.Ink),
        ) {
            thumb?.let {
                Image(
                    bitmap = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = wp.focus,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (selected) {
                Text(
                    "✓ IN USE",
                    color = Pal.Ink,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Pal.Accent, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                )
            }
        }
        Text(
            wp.name,
            color = Pal.Text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .background(Pal.Ink)
                .padding(horizontal = 10.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun RulesetRow(
    ruleset: Ruleset,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Pal.Accent.copy(alpha = 0.10f) else Color.Transparent)
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect,
            colors = RadioButtonDefaults.colors(selectedColor = Pal.Accent, unselectedColor = Pal.Muted),
        )
        Column(Modifier.weight(1f)) {
            Text(
                ruleset.name + if (ruleset.builtIn) " (default)" else "",
                color = Pal.Text,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${ruleset.maxErrors} wrong guesses · up to ${ruleset.maxChars} characters",
                color = Pal.Muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (!ruleset.builtIn) {
            SmallTextButton("Edit", onEdit)
            SmallTextButton("Delete", onDelete, color = Pal.Wrong)
        }
    }
}

private fun nextCustomName(rulesets: List<Ruleset>): String {
    val names = rulesets.map { it.name }.toSet()
    return generateSequence(1) { it + 1 }.map { "Custom $it" }.first { it !in names }
}

/** Inline ruleset editor. Save is always available; a blank name falls back to a default. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RulesetEditorPanel(
    initial: Ruleset?,
    defaultName: String,
    onCancel: () -> Unit,
    onSave: (name: String, maxChars: Int, maxErrors: Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: defaultName) }
    var chars by rememberSaveable { mutableIntStateOf(initial?.maxChars ?: Ruleset.CLASSIC.maxChars) }
    var errors by rememberSaveable { mutableIntStateOf(initial?.maxErrors ?: Ruleset.CLASSIC.maxErrors) }
    val plan = remember(errors) { FigurePlanner.plan(errors) }
    val bringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(Unit) {
        delay(150)
        bringIntoView.bringIntoView()
    }

    Column(
        Modifier
            .fillMaxWidth()
            .background(Pal.Ink.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .border(1.dp, Pal.Accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(14.dp),
    ) {
        Text(
            if (initial == null) "New ruleset" else "Edit ruleset",
            color = Pal.Text,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it.take(SettingsRepository.NAME_LIMIT) },
            label = { Text("Name") },
            singleLine = true,
            colors = fieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        NumberSetting(
            label = "Character limit",
            help = "Longest word or phrase the setter can enter, spaces included.",
            value = chars,
            range = Ruleset.MIN_CHARS..Ruleset.MAX_CHARS,
            onChange = { chars = it },
        )
        Spacer(Modifier.height(14.dp))
        NumberSetting(
            label = "Wrong guesses allowed",
            help = "Each miss draws: " + plan.describe(),
            value = errors,
            range = Ruleset.MIN_ERRORS..Ruleset.MAX_ERRORS,
            onChange = { errors = it },
        )
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(bringIntoView),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SecondaryButton("Cancel", onClick = onCancel, modifier = Modifier.weight(1f))
            PrimaryButton(
                "Save & use",
                onClick = { onSave(name.ifBlank { defaultName }, chars, errors) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/** A number picker: − / + buttons for exact values plus a slider for big jumps. */
@Composable
private fun NumberSetting(label: String, help: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    val sliderColors = SliderDefaults.colors(
        thumbColor = Pal.Accent,
        activeTrackColor = Pal.Accent,
        inactiveTrackColor = Pal.Muted.copy(alpha = 0.3f),
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )
    LabeledValue(label, "$value")
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepButton("−", "Decrease $label", enabled = value > range.first) { onChange(value - 1) }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(range)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
            colors = sliderColors,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        )
        StepButton("+", "Increase $label", enabled = value < range.last) { onChange(value + 1) }
    }
    Text(help, color = Pal.Muted, style = MaterialTheme.typography.bodySmall)
}

@Composable
private fun StepButton(symbol: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .size(44.dp)
            .clip(shape)
            .background(if (enabled) Pal.KeyIdle else Color.Transparent, shape)
            .border(1.dp, if (enabled) Pal.Muted.copy(alpha = 0.6f) else Pal.Muted.copy(alpha = 0.25f), shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            symbol,
            color = if (enabled) Pal.Text else Pal.Muted.copy(alpha = 0.5f),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun LabeledValue(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Pal.Text, modifier = Modifier.weight(1f))
        Text(
            value,
            color = Pal.Accent,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.width(40.dp),
        )
    }
}
