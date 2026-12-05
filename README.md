# LogicMind

![LogicMind uygulama kapağı](docs/branding/logicmind-cover.svg)


**Offline-first logic, number, memory, word and board-game collection for Android.**

Built with Kotlin, Jetpack Compose and Material 3. Minimum supported Android version: Android 10.

## Version 0.7.0

- Added dedicated Nonogram, Maze, Simon memory, Word Search, Sokoban, Slitherlink and Rush Hour game screens with difficulty-scaled boards or sequence speed
- Slitherlink checks numbered edge counts and validates a single closed loop; Rush Hour uses selectable cars, legal sliding and an exit condition
- Memory Match now keeps mismatched cards visible briefly before turning them back over
- Difficulty settings are applied before starting each game; dedicated engines use difficulty to adjust board size, puzzle density, number of pairs, sequence speed or AI strength where supported

- Full playable chess engine backed by Chesslib 1.3.7: legal moves, castling, en passant, promotion, check, checkmate, stalemate and draw detection
- Five chess AI difficulty levels with distinct move-selection/search behaviour
- 130 unique catalogue entries; every entry opens from a direct **Play** button
- 33 catalogue entries use dedicated game engines; remaining entries launch a category-based interactive practice mode while their specialised rule sets are developed
- Adaptive Sudoku board: 4×4 (Very Easy), 6×6 (Easy), 9×9 (Normal/Hard), 16×16 (Very Hard)
- Local Elo-style overall rating plus category ratings, match history, win/loss/draw counts and streaks
- An IQ-style performance index derived from the game's rating. It is not a clinical or standardized IQ test
- Custom Light and Custom Dark themes with independent hue controls, alongside the six preset/system options
- Saved theme and animation preferences
- Animated screen transitions, animated theme accents and responsive, scrollable game layouts
- Fully offline; no account or network service required

## Dedicated game engines

Chess, 2048, XOX, Sudoku, Nonogram, Color Nonogram, Maze, Simon Memory, Word Search, Sokoban, Lights Out, Memory Match, Minesweeper, Anagram, Nim, 15 Puzzle, Tower of Hanoi, Eight Queens, Connect Four, Mastermind, Peg Solitaire, Word Quiz, Number Patterns, Mental Math, Binary Puzzle, Checkers, Reversi, Color Sort and Reflex Grid. Some catalogue aliases share a common engine.

Other catalogue entries currently run an interactive practice mode selected by their category (word, number, memory, strategy or visual logic). These are launchable exercises, not yet complete implementations of every named puzzle's specialist rules.

## Ratings

The starting Elo rating is 1000. After a session, the player records a win, partial result or loss. Rating changes use a standard Elo-style expected-score calculation, with the selected difficulty acting as the opponent rating. The K-factor is higher for new profiles and settles as more results are recorded. Ratings are saved locally.

The IQ-style index is a display scale derived from the game rating; it must not be interpreted as a measured IQ score.

## Themes

System, Dark, Light, Purple Night, Emerald, Amber, Custom Light and Custom Dark. Custom Light and Custom Dark maintain separate accent hues.

## Build

GitHub Actions builds a debug APK using JDK 17 and Gradle 8.11.1:

```bash
gradle assembleDebug
```

Download the `LogicMind-debug-apk` artifact from the repository's Actions page after a successful run. The release workflow validates Kotlin compilation and packages the debug APK.

## Tech

- Kotlin
- Jetpack Compose
- Material 3
- Gradle
