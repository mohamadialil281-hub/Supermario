# Coin Rush — Android

A lightweight, portrait-mode 2D coin-catching game built with native Android Java.

## Gameplay
- Touch the left half of the screen to move left; touch the right half to move right.
- Catch falling coins. Each coin adds **1 point**.
- Every 10 coins advances the level and increases coin fall speed.
- Use the **EXIT** control in the top-right corner to leave the game.

The scenery and the original pixel-style hero are drawn directly in code; no third-party game assets are required.

## Build
Open this repository in Android Studio, or build with Gradle 8.9 and JDK 17:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Version
- Version: **1.0.0**
- Version code: **1**
