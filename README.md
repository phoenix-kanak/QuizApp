# QuizApp

A small single-screen-flow quiz app for Android, built with Jetpack Compose and Material 3. Questions are loaded from a bundled JSON asset; the app tracks your score, skips, and answer streaks, then shows a celebratory results screen.

## Features

- **Question flow** — one question at a time with multiple-choice options.
- **Instant feedback** — tapping an option reveals the correct answer (green) and, if you were wrong, your pick (red); the other options dim out. The quiz auto-advances after a short delay.
- **Skip / Next** — skip a question with the button or by swiping horizontally.
- **Streak tracking** — an animated 🔥 streak badge appears once you hit a streak threshold; the longest streak is reported at the end.
- **Progress** — an animated progress bar and a "Question X of Y" counter.
- **Results screen** — percentage correct, correct/skipped counts, longest streak, and a one-shot Lottie "blast" animation.
- **State preservation** — quiz progress survives configuration changes and process death via `SavedStateHandle`.
- **Polish** — splash screen, edge-to-edge layout, animated screen transitions, and looping Lottie banner on the question screen.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM — `ViewModel` + `StateFlow` exposing a sealed `QuizUiState`
- **Animation:** [Lottie Compose](https://github.com/airbnb/lottie-android)
- **Async:** Kotlin Coroutines
- **Data:** JSON asset parsed with `org.json`

### Build configuration

| | |
|---|---|
| `applicationId` | `com.example.quizapp` |
| `minSdk` | 24 |
| `targetSdk` | 36 |
| `compileSdk` | 37 |
| JVM target | 11 |

Versions are managed in the Gradle version catalog at `gradle/libs.versions.toml` (AGP, Kotlin, Compose BOM, Lottie, etc.).

## Project structure

```
app/src/main/
├── assets/
│   └── questions.json              # Quiz content (question, options, correctOptionIndex)
├── java/com/example/quizapp/
│   ├── MainActivity.kt             # Entry point: splash, edge-to-edge, sets QuizAppTheme + QuizApp
│   ├── data/
│   │   ├── Question.kt             # Question model
│   │   └── QuizRepository.kt       # Loads & parses questions.json off the main thread
│   ├── ui/
│   │   ├── state/
│   │   │   ├── QuizUiState.kt      # Sealed UI state: Loading / Error / Active / Result
│   │   │   └── QuizViewModel.kt    # Quiz logic; SavedStateHandle-backed progress
│   │   ├── screen/
│   │   │   ├── QuizApp.kt          # Root; routes UI state to a screen (+ Loading/Error)
│   │   │   ├── QuestionScreen.kt   # Question, options, progress, streak, skip/next
│   │   │   └── ResultScreen.kt     # Final score + blast animation
│   │   ├── components/
│   │   │   ├── OptionCard.kt       # Answer option card (idle/correct/wrong/disabled states)
│   │   │   └── StreakBadge.kt      # Animated streak badge
│   │   └── theme/
│   │       ├── Color.kt, Theme.kt, Type.kt   # Material theme (dark, navy canvas)
│   │       └── app/                # App design tokens layered on top of Material
│   │           ├── AppTheme.kt         # CompositionLocals + AppTheme.{dimens,colors,typography}
│   │           ├── AppDimensions.kt    # Spacing / sizing scale
│   │           ├── AppColorScheme.kt   # Semantic app colors (correct, wrong, accent, streak…)
│   │           └── AppTypography.kt     # App text styles (backed by Material Typography)
│   └── res/
│       ├── drawable/ic_fire.xml    # Fire icon (used by streak badge & result row)
│       └── raw/quiz.json, blast_anim.json   # Lottie animations
```

## Architecture

`MainActivity` creates a `QuizViewModel` (via a factory that injects `QuizRepository`) and hosts the Compose tree.

1. **Load** — `QuizRepository.getQuestions()` reads `assets/questions.json` on `Dispatchers.IO`, parses it, and validates each `correctOptionIndex`. Results are wrapped in `Result<...>`.
2. **State** — `QuizViewModel` reduces user actions into a single `StateFlow<QuizUiState>`. State is one of `Loading`, `Error`, `Active`, or `Result`.
3. **Render** — `QuizApp` collects the state with `collectAsStateWithLifecycle()` and renders the matching screen inside an `AnimatedContent`.
4. **Persistence** — index, score, skips, streak, selection, and reveal/finished flags are stored in `SavedStateHandle`, so an in-progress quiz is restored after rotation or process death.

Answering schedules an auto-advance after `REVEAL_DELAY_MS` (2s); skipping cancels it and moves on immediately.

### Theme layer

On top of the Material 3 theme, the app defines its own tokens accessed via a single `AppTheme` object inside composables:

- `AppTheme.dimens` — spacing/sizing scale (`AppDimensions`)
- `AppTheme.colors` — semantic colors like `correct`, `wrong`, `accent`, `streakForeground` (`AppColorScheme`)
- `AppTheme.typography` — text styles (`AppTypography`, backed by the Material `Typography`)

All three are provided as `CompositionLocal`s in `QuizAppTheme` (`theme/Theme.kt`).

## Quiz content

Questions live in `app/src/main/assets/questions.json` as an array of objects:

```json
[
  {
    "id": 1,
    "question": "Your question text?",
    "options": ["Option A", "Option B", "Option C", "Option D"],
    "correctOptionIndex": 0
  }
]
```

`correctOptionIndex` is zero-based and must be a valid index into `options`; the repository throws if it isn't. To change the quiz, edit this file — no code changes needed.

## Getting started

### Prerequisites

- Android Studio (recent stable release)
- JDK 11+
- An emulator or device running Android 7.0 (API 24) or higher

### Build & run

```bash
# from the project root
./gradlew installDebug      # build and install on a connected device/emulator
# or open the project in Android Studio and press Run ▶
```

### Useful Gradle tasks

```bash
./gradlew assembleDebug     # build a debug APK
./gradlew test              # run unit tests
./gradlew lint              # run Android Lint
```