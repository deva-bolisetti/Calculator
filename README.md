# LedgerCalc

LedgerCalc is an Android calculator with an editable calculation tape. Each row shows the operation and its running total, so you can see how a result was reached and correct an earlier entry.

Version 2.1.2 makes more room for calculations on smaller screens. The compact layout keeps **Clear** at the bottom of the keypad and moves **History** to the clock icon at the top.

**[Download LedgerCalc 2.1.2 for Android (APK)](https://github.com/deva-bolisetti/Calculator/releases/download/v2.1.2/LedgerCalc-2.1.2.apk)** · [Release notes](https://github.com/deva-bolisetti/Calculator/releases/tag/v2.1.2)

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

The SHA-256 checksum for `LedgerCalc-2.1.2.apk` should match this value.

```text
739a57bebb1a5de442a43556e11a2bea84ea1e8f09c3b36e746d38bff072d147
```
