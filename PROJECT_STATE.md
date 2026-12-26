# Project State — Dates Diff

Single source of truth for the **Dates Diff** Android app. Read this file before touching code so you do not need to scan or decode source files to understand current architecture, behavior, invariants, and working-tree status.

---

## 1. Project Identity & Build

- **App Name:** Dates Diff (`com.datediff.calculator`)
- **Repository:** `https://github.com/imranmahsud/Age-Diff-Calc.git` (branch `main`)
- **Version:** `1.2.0` (`versionCode 3`)
- **SDK Levels:** `minSdk 26` (Android 8.0), `targetSdk 34` (Android 14), `compileSdk 34`
- **Tech Stack:**
  - Kotlin `2.0.21`, JVM target `17`
  - Jetpack Compose BOM `2024.10.01`, Material 3, Material Icons Extended
  - `androidx.core:core-ktx:1.13.1`, `androidx.activity:activity-compose:1.9.3`
  - Gradle `8.9`, Android Gradle Plugin `8.7.2`, JDK `17`
  - JUnit `4.13.2`
- **Build & Test Commands:**
  - Windows PowerShell: `.\gradlew.bat testDebugUnitTest assembleDebug`
  - Unix/macOS: `./gradlew testDebugUnitTest assembleDebug`
  - Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`

---

## 2. Current Features & UI Behavior

Top bar renders `CenterAlignedTopAppBar("Dates Diff")` followed by a `SingleChoiceSegmentedButtonRow` with two tabs (`CalculatorTab`):

### Tab 1: `Date Diff` (`CalculatorTab.DATE_DIFF`)
- **From Date Card:** Starts blank. Shows `Clear` text button when non-blank.
- **To Date Card:** Defaults to `LocalDate.now()`. Shows `Today` text button when modified away from today.
- **Date Input Fields:** Side-by-side `DD / MM / YYYY` numeric `CompactNumericTextField`s (`BasicTextField` + `OutlinedTextFieldDefaults.DecorationBox` with compact `8.dp` vertical content padding, `1f` / `1f` / `1.45f` weights).
  - Auto-selects all text when a non-empty field is clicked/tapped or receives focus so new input replaces the existing value.
  - Auto-advances focus `DD` (2 digits) -> `MM` (2 digits) -> `YYYY` (4 digits), plus IME `Next` / `Done` actions.
  - Calendar icon (`FilledTonalIconButton`) opens Material 3 `DatePickerDialog` using UTC-safe conversion.
  - Fixed `16.dp` status slot below inputs: displays `EEE, dd MMM yyyy` when valid, inline error message when invalid, or empty when incomplete.
- **Controls:** `Reset` (clears From Date, resets To Date to today) and `Swap` (exchanges From Date and To Date).
- **Difference Result Card (`ResultCard`):** Visible only when both dates are `DateParseResult.Valid`.
  - Shows **Years**, **Months**, **Days** (`Period.between`) in tabular numerals (`tnum`).
  - Shows `Reversed (abs)` badge if `fromDate.isAfter(toDate)` and computes the positive difference.
  - Breakdown rows: **Total Days**, **Weeks & Days**, **Total Months & Days**.

### Tab 2: `Add to Date` (`CalculatorTab.ADD_TO_DATE`)
- **From Date Card:** Defaults to `LocalDate.now()`. Shows `Today` text button when modified; supports calendar picker.
- **Add Duration Card (`DurationInputCard`):** Three numeric `CompactNumericTextField`s with select-all on click/focus:
  - `Years` (max 4 digits), `Months` (max 4 digits), `Days` (max 5 digits).
  - Shows `Clear` button when non-blank. Blank parts default to `0L` when at least one part is filled; all-blank returns `DurationParseResult.Empty`.
  - Fixed `16.dp` status slot shows validation errors or `"Resulting year exceeds 9999"` when out of range.
- **Controls:** Full-width `Reset` button (resets From Date to today and clears duration).
- **Result Date Card (`AddedDateResultCard`):** Visible only when From Date is valid, duration is valid (non-empty), and resulting year is within `1..9999`.
  - Displays `dd / MM / yyyy` (`headlineMedium`, `tnum`), full weekday date (`EEEE, dd MMMM yyyy`), **Total Days Added**, and **Weeks & Days**.

---

## 3. Architecture & File Map

- `app/src/main/java/com/datediff/calculator/MainActivity.kt`
  - Edge-to-edge `ComponentActivity` hosting `DateDifferenceTheme { DateDifferenceScreen() }`.
- `app/src/main/java/com/datediff/calculator/DateDifferenceCalculator.kt`
  - Pure Kotlin date/duration parsing and arithmetic (no Android framework dependencies):
  - Models: `DateInputFields`, `DateParseResult` (`Incomplete`, `Valid`, `Invalid`), `DateDifference`, `DurationInputFields`, `DurationParseResult` (`Empty`, `Valid`, `Invalid`), `AddedDateResult`.
  - Functions: `parseDateFields`, `calculateDifference`, `localDateToUtcMillis`, `utcMillisToLocalDate`, `parseDurationFields`, `calculateAddedDate`.
- `app/src/main/java/com/datediff/calculator/ui/DateDifferenceScreen.kt`
  - Single-screen Compose UI and state holder (`DateDifferenceScreen`, `DateInputCard`, `DurationInputCard`, `CompactNumericTextField`, `ResultCard`, `AddedDateResultCard`, `SummaryUnitColumn`, `BreakdownRow`, `pluralize`).
  - Internal enums: `CalculatorTab` (`DATE_DIFF`, `ADD_TO_DATE`), `ActiveDateTarget` (`FROM`, `TO`, `ADD_FROM`).
- `app/src/main/java/com/datediff/calculator/ui/theme/Theme.kt`
  - `DateDifferenceTheme`: uses `dynamicDarkColorScheme` / `dynamicLightColorScheme` on Android 12+ (`Build.VERSION_CODES.S`), falling back to custom `LightColors` / `DarkColors` on API 26–30.
- `app/src/main/AndroidManifest.xml`
  - Launcher `MainActivity` (`exported="true"`, `windowSoftInputMode="adjustResize"`), adaptive launcher icons (`@mipmap/ic_launcher`).
- `app/src/main/res/`
  - `values/strings.xml` (`app_name` = `"Dates Diff"`), `values/themes.xml`, adaptive launcher icon drawables (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`) and mipmaps (`ic_launcher.xml`, `ic_launcher_round.xml`).
- `app/src/test/java/com/datediff/calculator/DateDifferenceCalculatorTest.kt`
  - 17 JUnit 4 unit tests:
    - 12 tests for Date Diff: multi-year diff, leap year 4-year span, leap day to non-leap Feb 28, leap day to Mar 1, end-of-month (Jan->Feb, Mar->Apr), same date, reversed range, invalid dates, incomplete inputs, zero-padded formatting, UTC millis round-trip.
    - 5 tests for Add to Date: leap-crossing addition, partial duration fields defaulting to 0, leap day & EOM clamping, zero duration, year `> 9999` returning `null`.
- `releases/DatesDiff-v1.2.0.apk`
  - Current `v1.2.0` APK with redesigned adaptive launcher icon, compact non-clipping input cards, and select-all on click/focus.
- `releases/DatesDiff-v1.1.0.apk`
  - Archived `v1.1.0` APK including `Date Diff` and `Add to Date` tabs.
- `releases/DatesDiff-v1.0.0.apk`
  - Initial `v1.0.0` APK (`Date Diff` tab only).

---

## 4. Design Invariants & Edge Cases

- **No Layout Shifts & Compact Fit:** Input cards use a fixed `28.dp` header row, compact `8.dp` vertical input padding, `10.dp` card vertical padding, `4.dp` inner spacing, and a fixed `16.dp` status/error slot (with `8.dp` screen item spacing) so toggling `Clear`/`Today` or validation messages never resizes cards and the bottom `ResultCard` fits without clipping. Non-scrolling `Column` layout.
- **UTC-Safe DatePicker:** `localDateToUtcMillis` and `utcMillisToLocalDate` anchor conversions to `ZoneOffset.UTC` so Material 3 `DatePicker` never shifts dates across local timezones.
- **Year Bounds:** Valid years are restricted to `1..9999` in both `parseDateFields` and `calculateAddedDate`.
- **Sequential Addition Order:** `calculateAddedDate` applies `fromDate.plusYears(years).plusMonths(months).plusDays(days)` and catches `DateTimeException` / `ArithmeticException`, returning `null` if out of bounds.

---

## 5. Working Tree & Release Status

- **Committed Baseline:** `v1.2.0` (`versionCode 3`) on `main` synced with `origin/main`, including redesigned adaptive launcher icon (`ic_launcher_monochrome` + gradient dual-calendar/diff badge), compact auto-selecting input cards, `Date Diff` and `Add to Date` tabs, 17 JUnit 4 unit tests, updated `README.md`, `releases/DatesDiff-v1.2.0.apk`, `PROJECT_STATE.md`, `AGENTS.md`, and `CLAUDE.md`.
- **GitHub Release & About:** Published latest release `v1.2.0` (`https://github.com/imranmahsud/Age-Diff-Calc/releases/tag/v1.2.0`) with `DatesDiff-v1.2.0.apk` attached, and populated repository description and topics (`android`, `apk`, `date-calculator`, `date-difference`, `jetpack-compose`, `kotlin`, `material3`).
- **Archived Releases:** `releases/DatesDiff-v1.0.0.apk` and `releases/DatesDiff-v1.1.0.apk` remain in `releases/`.

---

## 6. Change Log

- **2026-12-26 — Published GitHub Release `v1.2.0` & populated repository About metadata**
  - Updated `imranmahsud/Age-Diff-Calc` description and topics via `gh repo edit`.
  - Created latest GitHub Release `v1.2.0` (`https://github.com/imranmahsud/Age-Diff-Calc/releases/tag/v1.2.0`) with `DatesDiff-v1.2.0.apk` attached and fetched tag `v1.2.0`.
  - Files touched: `PROJECT_STATE.md`.
- **2026-12-26 — Released `v1.2.0` (`versionCode 3`) with new adaptive launcher icon & release APK**
  - Redesigned `ic_launcher_background.xml` and `ic_launcher_foreground.xml` with layered dual-calendar cards, gradients, and a bidirectional diff badge; added `ic_launcher_monochrome.xml` and wired it in `ic_launcher.xml` / `ic_launcher_round.xml`.
  - Bumped `versionCode` to `3` and `versionName` to `"1.2.0"` in `app/build.gradle.kts`, verified `.\gradlew.bat testDebugUnitTest assembleDebug` (`BUILD SUCCESSFUL`), copied `releases/DatesDiff-v1.2.0.apk`, updated `README.md`, and committed/pushed to `origin/main`.
  - Files touched: `ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `ic_launcher.xml`, `ic_launcher_round.xml`, `app/build.gradle.kts`, `README.md`, `releases/DatesDiff-v1.2.0.apk`, `PROJECT_STATE.md`.
- **2026-12-26 — Compact input cards & select-all on click/focus**
  - Replaced `OutlinedTextField`s in `DateInputCard` and `DurationInputCard` with `CompactNumericTextField` (`BasicTextField` + `OutlinedTextFieldDefaults.DecorationBox` using `8.dp` vertical content padding) to auto-select all text on tap/click or focus when non-empty.
  - Reduced vertical padding/spacing in `DateDifferenceScreen`, `DateInputCard`, and `DurationInputCard` (`28.dp` header, `16.dp` status slot, `10.dp` card vertical padding, `8.dp` outer spacing) so the bottom `ResultCard` fits without clipping.
  - Files touched: `DateDifferenceScreen.kt`, `PROJECT_STATE.md`.
  - Verification: `.\gradlew.bat testDebugUnitTest assembleDebug` passed (`BUILD SUCCESSFUL`).
- **2026-12-26 — Released `v1.1.0` (`versionCode 2`) with `Add to Date` APK & updated `README.md`**
  - Bumped `versionCode` to `2` and `versionName` to `"1.1.0"` in `app/build.gradle.kts`, verified `.\gradlew.bat testDebugUnitTest assembleDebug` (17 unit tests passed, debug APK built), copied `releases/DatesDiff-v1.1.0.apk`, updated `README.md`, and committed/pushed to `origin/main`.
  - Files touched: `app/build.gradle.kts`, `README.md`, `releases/DatesDiff-v1.1.0.apk`, `PROJECT_STATE.md`.
- **2026-12-26 — Verified tests/build and committed `Add to Date` + handoff docs to `origin/main`**
  - Verified `.\gradlew.bat testDebugUnitTest assembleDebug` (all 17 unit tests passed, debug APK built) and committed `Add to Date` tab, unit tests, `PROJECT_STATE.md`, `AGENTS.md`, and `CLAUDE.md` to `origin/main`.
  - Files touched: `DateDifferenceCalculator.kt`, `DateDifferenceScreen.kt`, `DateDifferenceCalculatorTest.kt`, `PROJECT_STATE.md`, `AGENTS.md`, `CLAUDE.md`.
- **2026-12-25 — Project handoff & persistent update rules added**
  - Created `PROJECT_STATE.md`, `AGENTS.md`, and `CLAUDE.md` to document current architecture, features, invariants, and working-tree state, and to require updating `PROJECT_STATE.md` after every command.
  - Files touched: `PROJECT_STATE.md`, `AGENTS.md`, `CLAUDE.md`.
  - Verification: File creation and `git status -sb` verified; no source files modified.
- **2026-12-25 — `Add to Date` tab implemented (uncommitted)**
  - Added duration parsing, date addition arithmetic (`plusYears -> plusMonths -> plusDays`), `Add to Date` segmented tab, `DurationInputCard`, `AddedDateResultCard`, and 5 JUnit tests.
  - Files touched: `DateDifferenceCalculator.kt`, `DateDifferenceScreen.kt`, `DateDifferenceCalculatorTest.kt`.
- **2026-12-25 — Initial release `v1.0.0` (`354a96d`, `6deb904`)**
  - Built `Dates Diff` Android app with `Date Diff` tab, `README.md`, and `releases/DatesDiff-v1.0.0.apk`.
