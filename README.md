# Voltora

A lightweight Android battery dashboard written in Java with no third-party Android libraries.

## Features
- Battery percentage and charging state
- Battery current, voltage and temperature when exposed by the device
- Estimated battery-side power
- Basic slow / standard / fast charging classification
- Battery condition reported by Android
- Adjustable in-app charge target alert while the app is open
- AMOLED-inspired dark UI with cyan and violet accents

## Build
Requires JDK 17, Gradle 8.9 and Android SDK Platform 35.
Run `gradle assembleDebug`.
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow is in `.github/workflows/build-apk.yml`.

## Android limitations
Current/voltage readings depend on device hardware. Power is an estimate at the battery, not a measurement of USB charger output. The target alert only runs while the app is open; it does not control charging. Battery condition is the Android-reported status, not a battery capacity percentage.
