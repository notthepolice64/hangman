package com.notthepolice64.hangman.settings

import androidx.annotation.DrawableRes
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import com.notthepolice64.hangman.R

/**
 * Backgrounds from the WiLD CORPS "Locations" art.
 *
 * The art is landscape and the app runs in portrait, so each picture is cropped to the
 * screen; [focus] keeps the interesting part of the scene in frame.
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
        Wallpaper("treehouse_falls", "Treehouse Falls", R.drawable.bg_treehouse_falls, BiasAlignment(0.15f, 0f)),
        Wallpaper("shielded_grove", "Shielded Grove", R.drawable.bg_shielded_grove),
        Wallpaper("command_hall", "Command Hall", R.drawable.bg_command_hall),
        Wallpaper("starship_lounge", "Starship Lounge", R.drawable.bg_starship_lounge),
        Wallpaper("landing_pad", "Landing Pad", R.drawable.bg_landing_pad),
        Wallpaper("launch_deck", "Launch Deck", R.drawable.bg_launch_deck, BiasAlignment(-0.1f, 0f)),
    )

    val default: Wallpaper get() = all.first()

    fun byId(id: String?): Wallpaper = all.firstOrNull { it.id == id } ?: default
}
