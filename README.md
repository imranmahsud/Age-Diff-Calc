# Dates Diff

**Version:** `1.0.0` (`versionCode 1`)  
**Package:** `com.datediff.calculator`  
**Minimum Android:** Android 8.0 (API 26)  
**Target SDK:** Android 14 (API 34)

A native Android app built with Kotlin, Jetpack Compose, and Material 3 that calculates the exact difference in **years, months, and days** between two dates in `DD/MM/YYYY` format.

## Features

- **Side-by-Side `DD / MM / YYYY` Input**: Three numeric fields (`DD`, `MM`, `YYYY`) per date with automatic focus advancement (`DD` → `MM` → `YYYY`) and inline validation.
- **Smart Defaults**: **From Date** starts blank; **To Date** defaults to the current date (`DD/MM/YYYY`) with a one-tap **Today** shortcut when modified.
- **Calendar Picker**: Material 3 `DatePickerDialog` on both dates using UTC-safe conversion so selected dates never shift across timezones.
- **Exact Calendar Arithmetic**: Uses `java.time.Period.between` and `ChronoUnit.DAYS` to handle leap years, variable month lengths, and end-of-month transitions accurately.
- **Detailed Breakdown**: Displays **Years**, **Months**, and **Days** alongside **Total Days**, **Weeks & Days**, and **Total Months & Days**.
- **Reversed Range Support**: Automatically computes the absolute difference if the From Date is later than the To Date and marks it as `Reversed (abs)`.
- **Clean Fixed Layout**: Non-scrolling, fit-to-screen Material 3 interface where input boxes stay fixed in size and the Difference card appears only when a valid difference is calculated (and clears on **Reset**).
- **Quick Controls**: **Reset** (clears From Date, resets To Date to today, hides Difference card) and **Swap** (exchanges From and To dates).

## Download & Install

Prebuilt APK for version `1.0.0`:

- [`releases/DatesDiff-v1.0.0.apk`](releases/DatesDiff-v1.0.0.apk)

Install via ADB:

```bash
adb install -r releases/DatesDiff-v1.0.0.apk
```

Or download `DatesDiff-v1.0.0.apk` directly on your Android device (Android 8.0+) and install it.

## Build from Source

### Prerequisites

- JDK 17
- Android SDK Platform 34 and Build-Tools 34.0.0

### Commands

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

The compiled APK is output to `app/build/outputs/apk/debug/app-debug.apk`.

## Project Structure

```text
.
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/datediff/calculator/
│       │   │   ├── DateDifferenceCalculator.kt   # Date parsing, Period/ChronoUnit math, UTC helpers
│       │   │   ├── MainActivity.kt               # Edge-to-edge Compose entry point
│       │   │   └── ui/
│       │   │       ├── DateDifferenceScreen.kt   # Fixed-layout UI & Material 3 DatePickerDialog
│       │   │       └── theme/Theme.kt            # Material 3 light/dark & dynamic color theme
│       │   └── res/                              # Adaptive launcher icon, strings, themes
│       └── test/
│           └── java/com/datediff/calculator/
│               └── DateDifferenceCalculatorTest.kt # 12 unit tests (leap years, EOM, validation, UTC)
├── releases/
│   └── DatesDiff-v1.0.0.apk
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Tech Stack

- **Language:** Kotlin 2.0.21
- **UI:** Jetpack Compose (BOM `2024.10.01`), Material 3, Material Icons Extended
- **Date/Time:** `java.time.LocalDate`, `java.time.Period`, `java.time.temporal.ChronoUnit`
- **Build System:** Gradle 8.9, Android Gradle Plugin 8.7.2
- **Testing:** JUnit 4

## Release Notes

### v1.0.0
- Initial release of **Dates Diff**.
- Side-by-side `DD / MM / YYYY` inputs with auto-advance and calendar picker.
- Accurate years, months, days, weeks, and total days calculation.
- Fixed-size input/output cards, conditional Difference card, and custom adaptive launcher icon.
