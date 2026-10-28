package com.notthepolice64.hangman.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.runtime.mutableFloatStateOf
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

        // ------------------------------------------------ Rulesets
        Panel(Modifier.fillMaxWidth()) {
            SectionLabel("Rulesets")
            Text(
                "The selected ruleset applies to the next round.",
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
            SecondaryButton("+ New ruleset", onClick = { editingId = "" })
        }
        Spacer(Modifier.height(8.dp))
    }

    editingId?.let { id ->
        val existing = settings.rulesets.firstOrNull { it.id == id && !it.builtIn }
        RulesetEditor(
            initial = existing,
            onDismiss = { editingId = null },
            onSave = { name, chars, errors ->
                val savedId = repo.saveRuleset(name, chars, errors, existing?.id)
                if (existing == null) repo.setActiveRuleset(savedId)
                editingId = null
            },
        )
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

@Composable
internal fun RulesetEditor(
    initial: Ruleset?,
    onDismiss: () -> Unit,
    onSave: (name: String, maxChars: Int, maxErrors: Int) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initial?.name ?: "") }
    var chars by rememberSaveable { mutableFloatStateOf((initial?.maxChars ?: Ruleset.CLASSIC.maxChars).toFloat()) }
    var errors by rememberSaveable { mutableFloatStateOf((initial?.maxErrors ?: Ruleset.CLASSIC.maxErrors).toFloat()) }
    val errorCount = errors.roundToInt()
    val plan = remember(errorCount) { FigurePlanner.plan(errorCount) }
    val sliderColors = SliderDefaults.colors(
        thumbColor = Pal.Accent,
        activeTrackColor = Pal.Accent,
        inactiveTrackColor = Pal.Muted.copy(alpha = 0.3f),
        activeTickColor = Color.Transparent,
        inactiveTickColor = Color.Transparent,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141B2E),
        titleContentColor = Pal.Text,
        textContentColor = Pal.Text,
        title = { Text(if (initial == null) "New ruleset" else "Edit ruleset") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(SettingsRepository.NAME_LIMIT) },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(16.dp))
                LabeledValue("Character limit", "${chars.roundToInt()}")
                Slider(
                    value = chars,
                    onValueChange = { chars = it },
                    valueRange = Ruleset.MIN_CHARS.toFloat()..Ruleset.MAX_CHARS.toFloat(),
                    steps = Ruleset.MAX_CHARS - Ruleset.MIN_CHARS - 1,
                    colors = sliderColors,
                )
                Text(
                    "Longest word or phrase the setter can enter, spaces included.",
                    color = Pal.Muted,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(16.dp))
                LabeledValue("Wrong guesses allowed", "$errorCount")
                Slider(
                    value = errors,
                    onValueChange = { errors = it },
                    valueRange = Ruleset.MIN_ERRORS.toFloat()..Ruleset.MAX_ERRORS.toFloat(),
                    steps = Ruleset.MAX_ERRORS - Ruleset.MIN_ERRORS - 1,
                    colors = sliderColors,
                )
                Text("Each miss draws:", color = Pal.Muted, style = MaterialTheme.typography.bodySmall)
                Text(
                    plan.describe(),
                    color = Pal.Text,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        },
        confirmButton = {
            SmallTextButton(
                "Save",
                { onSave(name, chars.roundToInt(), errorCount) },
                enabled = name.isNotBlank(),
            )
        },
        dismissButton = { SmallTextButton("Cancel", onDismiss, color = Pal.Muted) },
    )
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
