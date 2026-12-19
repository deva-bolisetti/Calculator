# LedgerCalc

LedgerCalc is an Android calculator with an editable calculation tape. Each row shows the operation and its running total, so you can see how a result was reached and correct an earlier entry.

**New in 2.1.4** — Edit a calculation inside parentheses without losing the cursor. Tap an existing row, wrap its value in parentheses, and correct individual digits. The rows below recalculate when the expression is complete.

**[Download LedgerCalc 2.1.4 for Android (APK)](https://github.com/deva-bolisetti/Calculator/releases/download/v2.1.4/LedgerCalc-2.1.4.apk)** · [Release notes](https://github.com/deva-bolisetti/Calculator/releases/tag/v2.1.4)

## See LedgerCalc in action

[![LedgerCalc walkthrough showing running totals, row editing, percentages and adding saved History results](docs/ledgercalc-demo.gif)](https://github.com/deva-bolisetti/Calculator/releases/download/v2.1.4/LedgerCalc-2.1.4-walkthrough.mp4)

[Download the walkthrough (MP4, 39 seconds)](https://github.com/deva-bolisetti/Calculator/releases/download/v2.1.4/LedgerCalc-2.1.4-walkthrough.mp4)

**Add results from History** (0:23) — Tap the clock icon, choose **Select results**, then tap **225** and **70**. Choose **Add** and **Save as new tape**. The new tape shows `225 + 70 = 295`, and History keeps both original calculations.

## Install

LedgerCalc requires Android 8.0 or newer. Download the APK on your Android device and open it to install. If Android asks for permission, allow the browser or file manager you used to install the app. To update an existing installation, open the new APK and choose **Update**.

## Use the calculator

- **Check each step.** Enter `10 + 20 + 30` to see running totals of `10.00`, `30.00`, and `60.00`. Press **=** to save the finished tape in History.
- **Calculate percentages.** Enter `15,000 × 1.5%` to get `225.00`. Multiplication and division keep the precision of the percentage factor.
- **Correct an entry.** Tap an earlier row, place the cursor between digits, and use the keypad to edit. The following totals update as you type. Press **=** to save.
- **Group an existing value.** On the first row of `10 + 20 + 30`, tap `10`, then press **(**, **×**, **2**, **)** and **=**. The tape now reads `(10 × 2) + 20 + 30` and totals `70.00`.
- **Combine saved results.** In **History → Select results**, tap two or more calculations, choose **Add** or **Subtract**, then **Save as new tape**. Subtraction follows the numbered selection order. The new tape copies the selected totals and keeps the original calculations in History.
- **Share a tape.** Open the calculator menu to share it as text or PDF.

## Build from source

Open the project root in Android Studio and sync Gradle. The project uses Kotlin, Jetpack Compose, and Android SDK 37. To build a debug APK and run the JVM unit tests on Windows, run:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

On macOS or Linux, use `./gradlew assembleDebug testDebugUnitTest`.

## Verify the download

The SHA-256 checksum for `LedgerCalc-2.1.4.apk` should match this value.

```text
22cac3ad12e54d23baf05622792a658e9624f6828ea8e48fa2401e137238fa38
```
