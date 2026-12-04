# LogicMind

**An offline collection of logic, number, memory, word and board games for Android.**

LogicMind is built with Kotlin, Jetpack Compose and Material 3. It targets Android 10+ and keeps its catalogue and game content on-device.

## Current release: 0.3.0

- 128 catalogue entries with search and category labels
- 24 directly launchable catalogue entries backed by 20 playable game engines
- Five difficulty choices on game detail pages
- Six appearance options: System, Dark, Light, Purple Night, Emerald and Amber
- Compact game rows with a direct **Play** action for implemented games
- Scrollable game screens and responsive boards designed to avoid clipped labels and controls
- Local-only play; no sign-in or online match service

## Playable games

2048, XOX, Mini Sudoku (4×4), Lights Out, Memory Match, Minesweeper, Anagram, Nim (against a simple computer opponent), 15 Puzzle, Tower of Hanoi, Eight Queens, Connect Four, Mastermind, Peg Solitaire, Word Quiz, Number Patterns, Mental Math, Binary Puzzle, Checkers and Reversi.

Some catalogue entries are still planned and open a detail page marked as in development rather than pretending to be playable. Several catalogue variants share the same game engine, which is why the number of launchable entries is higher than the number of distinct engines.

## Build

The GitHub Actions workflow builds a debug APK using JDK 17 and Gradle 8.11.1:

```bash
gradle assembleDebug
```

After a successful **Android CI** run, download the `LogicMind-debug-apk` artifact from the repository's Actions page.

## Tech

- Kotlin
- Jetpack Compose
- Material 3
- Gradle
