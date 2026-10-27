package com.notthepolice64.hangman.games.hangman

import kotlin.random.Random

/** Built-in words for when the setter wants the phone to pick. Each has a hint. */
object WordBank {
    data class Entry(val word: String, val hint: String)

    val entries = listOf(
        Entry("WATERFALL", "Nature"),
        Entry("TREEHOUSE", "A home up high"),
        Entry("STARSHIP", "Travels between worlds"),
        Entry("HANGAR", "Where aircraft rest"),
        Entry("COMPASS", "Points north"),
        Entry("LANTERN", "Light you can carry"),
        Entry("JUNGLE", "Dense and green"),
        Entry("VOLCANO", "Mountain with a temper"),
        Entry("GALAXY", "Billions of stars"),
        Entry("ASTEROID", "Space rock"),
        Entry("TELESCOPE", "See far away"),
        Entry("PENGUIN", "Bird that can't fly"),
        Entry("OCTOPUS", "Eight arms"),
        Entry("CHAMELEON", "Changes colour"),
        Entry("PUZZLE", "Pieces fit together"),
        Entry("KEYBOARD", "Typing tool"),
        Entry("BICYCLE", "Two wheels"),
        Entry("SANDWICH", "Lunch between bread"),
        Entry("PINEAPPLE", "Spiky tropical fruit"),
        Entry("THUNDER", "Follows lightning"),
        Entry("BLIZZARD", "Snowstorm"),
        Entry("TREASURE MAP", "X marks the spot"),
        Entry("SECRET BASE", "Hidden headquarters"),
        Entry("SHOOTING STAR", "Make a wish"),
        Entry("ROLLER COASTER", "Theme park ride"),
        Entry("HOT CHOCOLATE", "Warm winter drink"),
        Entry("CAMPFIRE STORY", "Told after dark"),
        Entry("FORCE FIELD", "Invisible shield"),
        Entry("LAUNCH PAD", "Where rockets leave from"),
        Entry("MISSION CONTROL", "Ground team for a flight"),
        Entry("ROBOT", "Machine helper"),
        Entry("WIZARD", "Casts spells"),
        Entry("DRAGON", "Breathes fire"),
        Entry("CASTLE", "Royal home"),
        Entry("PIRATE", "Sails for gold"),
        Entry("MAGNET", "Attracts metal"),
        Entry("RAINBOW", "After the rain"),
        Entry("HELICOPTER", "Spinning blades"),
        Entry("SUBMARINE", "Travels underwater"),
        Entry("BACKPACK", "Carried on your back"),
    )

    /** A random entry that fits within [maxChars], or null if none do. */
    fun random(maxChars: Int, random: Random = Random.Default): Entry? =
        entries.filter { it.word.length <= maxChars }.randomOrNull(random)
}
