# Brain Tease

A brain teaser game for Android, built with Kotlin and Jetpack Compose.
Final project for CSC 438 Mobile Application Development, CUNY College of Staten Island, Fall 2026.

**Current state:** all the features below are built.

## Features
- **Player profiles:** separate saved progress for each player on the device.
- **Color game:** match a hidden combination of red, green, yellow and blue boxes.
  - Starts with 4 boxes and adds one every 10 levels, up to 10.
  - Per-box hints from the second wrong try on a puzzle.
- **Riddle game:** multiple-choice riddles from an online API. Keep guessing until correct.
- **Daily word:** guess a 5-letter word in 6 tries, once a day per player. A new word arrives at 6:00 AM.
  The word lists come from the MIT-licensed `an-array-of-english-words` package (see `words-license.txt`).
- **Home map:** shows progress toward the next reward.
- **Picture unlocks:** every 10 completed challenges (any game) unlocks a picture, shown in a scrollable list.

## Tech stack
| Area | Tool |
|---|---|
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose |
| Database | Room |
| API | Retrofit with kotlinx.serialization |
| Riddle source | https://riddles-api.vercel.app |
| Tests | JUnit |

## Project structure
    app/src/main/java/com/example/braintease/
    ├── MainActivity.kt   app entry point
    ├── model/            data classes and game rules
    ├── data/             Room database and repositories
    ├── network/          riddle API service
    └── ui/               screens, ViewModels and theme

## Getting started
1. Clone the repository.
2. In Android Studio choose **Open** and select the project folder.
3. Wait for the Gradle sync to finish.
4. Pick an emulator or phone (Android 7.0, API 24, or newer) and press **Run**.

## Team workflow
- `main` should always build.
- Do each feature on its own branch, then open a pull request.

        git checkout main
        git pull
        git checkout -b feature/color-game
        # work, then:
        git add .
        git commit -m "Add color game screen"
        git push -u origin feature/color-game

## Team
- Tyrice Williams
- Irrisa
