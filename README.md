# LedgerCalc

LedgerCalc is an Android calculator with an editable calculation tape. Each row shows the operation and its running total, so you can see how a result was reached and correct an earlier entry.

In version 2.1.3, tap the clock icon at the top right to open **History** on any phone. Removing the bottom tabs gives the calculation tape more room. Use the back arrow or Android's Back gesture to return to the calculator. Large tablet layouts keep the sidebar.

**[Download LedgerCalc 2.1.3 for Android (APK)](https://github.com/deva-bolisetti/Calculator/releases/download/v2.1.3/LedgerCalc-2.1.3.apk)** · [Release notes](https://github.com/deva-bolisetti/Calculator/releases/tag/v2.1.3)

## Install

LedgerCalc requires Android 8.0 or newer. Download the APK on your Android device and open it to install. If Android asks for permission, allow the browser or file manager you used to install the app. To update an existing installation, open the new APK and choose **Update**.

## Use the calculator

- **Check each step.** Enter `10 + 20 + 30` to see running totals of `10.00`, `30.00`, and `60.00`. Press **=** to save the finished tape in History.
- **Calculate percentages.** Enter `15,000 × 1.5%` to get `225.00`. Multiplication and division keep the precision of the percentage factor.
- **Correct an entry.** Tap an earlier row, place the cursor between digits, and use the keypad to edit. The following totals update as you type. Press **=** to save.
- **Combine saved results.** In **History → Select results**, tap two or more calculations, choose **Add** or **Subtract**, then **Save as new tape**. Subtraction follows the numbered selection order. The new tape copies the selected totals and keeps the original calculations in History.
- **Share a tape.** Open the calculator menu to share it as text or PDF.

## Build from source

Open the project root in Android Studio and sync Gradle. The project uses Kotlin, Jetpack Compose, and Android SDK 37. To build a debug APK and run the JVM unit tests on Windows, run:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

On macOS or Linux, use `./gradlew assembleDebug testDebugUnitTest`.

## Verify the download

The SHA-256 checksum for `LedgerCalc-2.1.3.apk` should match this value.

```text
f4fc0e323d074cda6fd1ca887aaaf3bc725bb8110bbf0dd5f92dea1d851fa195
```
