# LogicMind

**Offline brain-training and logic puzzle collection for Android.**

LogicMind brings 15 compact puzzle games into one clean, dark-themed app. The first milestone establishes the Android project, the game catalogue UI, and an automated debug APK build.

## Included in the first milestone

- Dark Material 3 interface with violet accents
- Searchable catalogue of 15 planned games
- Android 10+ baseline (minSdk 29)
- Fully offline-first architecture; no account or network permission
- GitHub Actions workflow for debug APK builds

## Game catalogue

1. Sudoku
2. Nonogram
3. 2048
4. Lights Out
5. Slitherlink
6. Mastermind
7. Tangram
8. Matchstick Puzzles
9. Knight's Tour
10. River Crossing
11. Pattern Master
12. Maze
13. Memory Match
14. Binary Puzzle
15. Logic Grid

> The current build is the app shell and catalogue. Individual playable game engines will be added in upcoming milestones.

## Build

The GitHub Actions workflow runs on pushes to `main` and can also be started manually from the Actions tab. Download the `LogicMind-debug-apk` artifact after a successful run.

Local build requires JDK 17 and Android SDK 35:

```bash
gradle assembleDebug
```

## Tech

- Kotlin
- Jetpack Compose
- Material 3
- Gradle
