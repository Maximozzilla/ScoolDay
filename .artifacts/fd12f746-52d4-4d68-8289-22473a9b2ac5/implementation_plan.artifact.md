# Implementation Plan - School KG Games App

This plan outlines the migration of the project from a C++ Native Game boilerplate to a modern Jetpack Compose-based application, including educational games for Kindergarten kids.

## User Review Required

> [!IMPORTANT]
> The project will be transitioned from a Native C++ Game engine to Jetpack Compose. The existing C++ code and native build configuration will be disabled/removed to streamline the project for UI-heavy educational games.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Claude/Skool/gradle/libs.versions.toml)
- Add Compose BOM and related libraries (UI, Material 3, Activity Compose, Lifecycle).
- Add Navigation Compose.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Claude/Skool/app/build.gradle.kts)
- Enable Compose build feature.
- Add Compose dependencies.
- Remove `externalNativeBuild` and `prefab` settings to clean up native configuration.

---

### Core Application

#### [MODIFY] [MainActivity.kt](file:///C:/Claude/Skool/app/src/main/java/com/example/skool/MainActivity.kt)
- Change base class to `ComponentActivity`.
- Remove native library loading.
- Set up Compose content with a navigation host.

#### [NEW] [Theme.kt](file:///C:/Claude/Skool/app/src/main/java/com/example/skool/ui/theme/Theme.kt)
- Define a colorful, kid-friendly Material 3 theme.

---

### UI & Games

#### [NEW] [MainMenuScreen.kt](file:///C:/Claude/Skool/app/src/main/java/com/example/skool/ui/screens/MainMenuScreen.kt)
- A simple, icon-based menu to choose games.

#### [NEW] [GuessLetterScreen.kt](file:///C:/Claude/Skool/app/src/main/java/com/example/skool/ui/screens/GuessLetterScreen.kt)
- Game: "Guess the Beginning Letter".
- Displays an image (Material Icon for now) and choice of letters.

#### [NEW] [PhoneticMatchScreen.kt](file:///C:/Claude/Skool/app/src/main/java/com/example/skool/ui/screens/PhoneticMatchScreen.kt)
- Game: "Match the Sound".
- Uses Text-to-Speech (TTS) to play a letter sound and asks to pick the correct letter or object.

## Verification Plan

### Automated Tests
- Build the project using `./gradlew assembleDebug`.
- Run Compose UI tests for game logic (optional, if time permits).

### Manual Verification
- Deploy to an emulator/device.
- Verify navigation between games.
- Test "Guess the Letter" interaction and feedback.
- Test "Match the Sound" audio feedback.
