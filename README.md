# Hangman

A local, pass-and-play hangman game for Android. Two players share one phone: one sets a word
or phrase (with an optional hint), then hands the phone over and the other guesses letters
before the stick figure is finished.

Kotlin + Jetpack Compose. No network, no accounts, no saved history; settings stay on the device.

## Features

- **Main menu:** New game, Settings.
- **Watermark:** a small "Alan Consulting LLC" mark at the bottom of every page.
- **Game flow:** Player 1 enters the word (shown while typing, with a Hide option), then a hand-off screen,
  then Player 2 guesses on a large on-screen A–Z keyboard; a wrong letter is crossed out with an X and can't be tapped again. Each game stands alone: no rounds,
  no score. When it ends you can start a new game or go back to the menu.
- **Animated stick figure:** each part draws itself in when it appears. On a loss the figure
  sways and gets X eyes. On a win he drops out of the noose, grows any missing limbs, smiles and
  dances. It sits in a compact strip so the word gets the space.
- **Backgrounds:** six illustrated portrait wallpapers (Deep Space, Jungle, Desert Pyramids,
  Bubble Spacewalk, Orange Savanna, Country Mountains). Text always sits on dark panels. The
  colours were checked against the brightest pixels of every wallpaper, and all text is at least
  7.4:1 contrast (WCAG AAA).
- **Rulesets:** the default **Classic** ruleset uses conventional rules: the gallows is already
  standing, six misses lose (head, body, two arms, two legs), up to 30 characters. You can
  create, edit and delete custom rulesets in Settings:
  - character limit, 3–60 (spaces count)
  - wrong-guess limit, 1–12. With fewer than 6, each miss adds several body parts. With more
    than 6, the gallows and finally the face are drawn by misses too.

Guessable letters are A–Z. Digits, spaces and `' - . , ! ? & :` are allowed and shown from the start.

## Build

- **Android Studio:** open this folder, then Build ▸ Build APK(s).
- **Command line:** `./gradlew assembleDebug` produces `app/build/outputs/apk/debug/app-debug.apk`.
- **CI:** every push to `main` runs the unit tests and uploads the debug APK as the
  `hangman-debug-apk` artifact (see `.github/workflows/build.yml`).

Requires JDK 17. minSdk 26 (Android 8.0), targetSdk 35.

## Layout

```
app/src/main/java/com/notthepolice64/hangman/
  MainActivity.kt, AppViewModel.kt   screen routing
  core/GameRegistry.kt               PassPlayGame interface + list of games
  games/hangman/                     engine, figure plan, figure drawing, screens, word bank
  settings/                          rulesets, wallpapers, SharedPreferences repository
  ui/                                theme/palette, background, menu, settings
```

### Adding another game

Implement `PassPlayGame` in a new package under `games/` and add it to `GameRegistry.games`.
Once more than one game is registered, **New game** opens a game picker automatically.
