package com.deva.ledgercalc.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Paper,
    secondary = Accent,
    onSecondary = Paper,
    secondaryContainer = Color(0xFFC4EAD9),
    onSecondaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFDFEEE6),
    onSurfaceVariant = Color(0xFF435B51),
    outline = Rule,
    error = Negative
)

private val DarkScheme = darkColorScheme(
    primary = InkLight,
    onPrimary = Color(0xFF101418),
    secondary = AccentLight,
    onSecondary = Color(0xFF2A1B0C),
    secondaryContainer = Color(0xFF285548),
    onSecondaryContainer = InkLight,
    background = PaperDark,
    onBackground = Color(0xFFE6E2DA),
    surface = PaperDark,
    onSurface = Color(0xFFE6E2DA),
    surfaceVariant = Color(0xFF23362F),
    onSurfaceVariant = Color(0xFFB6CCC0),
    outline = RuleDark,
    error = NegativeLight
)

/**
 * Dynamic colour is deliberately off: a user's wallpaper tint would recolour the paper and the
 * rule, and this app's look is a receipt. Consistency is worth more than personalisation here.
 */
@Composable
fun LedgerCalcTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = Typography,
        content = content
    )
}
