# Super Mario Jump — Android

A portrait-mode Android platform-jumping game inspired by Doodle Jump, starring an original pixel-style red-capped hero.

## Gameplay
- The hero jumps automatically whenever he lands on a platform.
- Touch and hold the left or right half of the screen to steer.
- Land on platforms and avoid falling below the screen.
- Some platforms move horizontally.
- Collect floating coins for bonus points.
- The camera follows the hero upward; score and best score are shown.
- Tap after Game Over to restart.

## Build
Open in Android Studio, or build with Gradle 8.9 and JDK 17:

```bash
gradle assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow builds the debug APK on each push to `main` and uploads it as an artifact named `SuperMario-Jump-debug-apk`.

## Version
- Version: **2.0.0**
- Version code: **2**
