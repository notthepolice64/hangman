package com.notthepolice64.hangman.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Palette. Every colour used for text was checked for contrast against the panel colour
 * blended over the brightest 0.5% of pixels in each wallpaper (worst case):
 *   Text ≥ 11.8:1, Muted ≥ 8.3:1, Accent ≥ 9.4:1, Gold ≥ 9.0:1, Wrong ≥ 7.4:1,
 *   keyboard key text ≥ 8.6:1. Accent buttons use Ink text on Accent (14.1:1).
 * Nothing is placed directly on the wallpaper without a Panel (or Panel-coloured pill).
 */
object Pal {
    val Ink = Color(0xFF0A0F1E)
    val Text = Color(0xFFF4F6FB)
    val Muted = Color(0xFFC9D1E0)
    val Accent = Color(0xFF6CF7A4)      // WiLD CORPS glow green
    val Wrong = Color(0xFFFFB3A8)
    val Gold = Color(0xFFFFD27A)

    /** Panel fill: Ink at 78% over a wallpaper that is already dimmed 30% (see AppBackground). */
    val Panel = Ink.copy(alpha = 0.78f)
    val PanelBorder = Accent.copy(alpha = 0.28f)
    val ScreenScrim = Ink.copy(alpha = 0.30f)
    val KeyIdle = Color.White.copy(alpha = 0.10f)
}

private val colorScheme = darkColorScheme(
    primary = Pal.Accent,
    onPrimary = Pal.Ink,
    secondary = Pal.Gold,
    onSecondary = Pal.Ink,
    background = Pal.Ink,
    onBackground = Pal.Text,
    surface = Pal.Ink,
    onSurface = Pal.Text,
    surfaceVariant = Color(0xFF1A2135),
    onSurfaceVariant = Pal.Muted,
    surfaceContainerHigh = Color(0xFF141B2E),
    error = Pal.Wrong,
    onError = Pal.Ink,
    outline = Pal.Muted,
)

private val typography = Typography().let { t ->
    t.copy(
        displayLarge = t.displayLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 6.sp),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
    )
}

val SlotTextStyle = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)

@Composable
fun HangmanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
}

val PanelShape = RoundedCornerShape(20.dp)

/** Dark translucent card that all text sits on. */
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .background(Pal.Panel, PanelShape)
            .border(1.dp, Pal.PanelBorder, PanelShape)
            .padding(padding),
        content = content,
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Pal.Accent,
            contentColor = Pal.Ink,
            disabledContainerColor = Pal.Muted.copy(alpha = 0.22f),
            disabledContentColor = Pal.Muted,
        ),
    ) { Text(text.uppercase(), style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.5.dp, if (enabled) Pal.Text.copy(alpha = 0.7f) else Pal.Muted.copy(alpha = 0.3f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Pal.Ink.copy(alpha = 0.35f),
            contentColor = Pal.Text,
            disabledContentColor = Pal.Muted.copy(alpha = 0.7f),
        ),
    ) { Text(text.uppercase(), style = MaterialTheme.typography.labelLarge) }
}

@Composable
fun SmallTextButton(text: String, onClick: () -> Unit, color: Color = Pal.Accent, enabled: Boolean = true) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(text, color = if (enabled) color else Pal.Muted.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
    }
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Pal.Text,
    unfocusedTextColor = Pal.Text,
    focusedContainerColor = Pal.Ink.copy(alpha = 0.6f),
    unfocusedContainerColor = Pal.Ink.copy(alpha = 0.6f),
    focusedBorderColor = Pal.Accent,
    unfocusedBorderColor = Pal.Muted.copy(alpha = 0.6f),
    focusedLabelColor = Pal.Accent,
    unfocusedLabelColor = Pal.Muted,
    cursorColor = Pal.Accent,
    focusedSupportingTextColor = Pal.Muted,
    unfocusedSupportingTextColor = Pal.Muted,
    errorSupportingTextColor = Pal.Wrong,
    errorBorderColor = Pal.Wrong,
    errorLabelColor = Pal.Wrong,
    errorTextColor = Pal.Text,
    errorContainerColor = Pal.Ink.copy(alpha = 0.6f),
    errorCursorColor = Pal.Wrong,
    focusedTrailingIconColor = Pal.Accent,
    unfocusedTrailingIconColor = Pal.Muted,
    errorTrailingIconColor = Pal.Wrong,
)

@Composable
fun SectionLabel(text: String, color: Color = Pal.Accent, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        color = color,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier.padding(bottom = 6.dp),
    )
}
