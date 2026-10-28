package com.notthepolice64.hangman.settings

import androidx.annotation.DrawableRes
import androidx.compose.ui.Alignment
import com.notthepolice64.hangman.R

/**
 * Illustrated backgrounds, drawn in portrait (1080x2340) to fit the phone. On screens with a
 * different aspect ratio the picture is cropped; [focus] keeps the subject in frame.
 *
 * Text never sits directly on the art: every screen dims the wallpaper and puts text on
 * dark panels (see ui/Theme.kt). The panel/scrim values were checked against the brightest
 * pixels of each image so body text stays above 7:1 contrast and coloured accents above 4.5:1.
 */
data class Wallpaper(
    val id: String,
    val name: String,
    @DrawableRes val resId: Int,
    val focus: Alignment = Alignment.Center,
)

object Wallpapers {
    val all = listOf(
        Wallpaper("deep_space", "Deep Space", R.drawable.bg_deep_space),
        Wallpaper("jungle", "Jungle", R.drawable.bg_jungle),
        Wallpaper("desert_pyramids", "Desert Pyramids", R.drawable.bg_desert_pyramids),
        Wallpaper("bubble_spacewalk", "Bubble Spacewalk", R.drawable.bg_bubble_spacewalk),
        Wallpaper("orange_savanna", "Orange Savanna", R.drawable.bg_orange_savanna),
        Wallpaper("country_mountains", "Country Mountains", R.drawable.bg_country_mountains),
    )

    val default: Wallpaper get() = all.first()

    fun byId(id: String?): Wallpaper = all.firstOrNull { it.id == id } ?: default
}
