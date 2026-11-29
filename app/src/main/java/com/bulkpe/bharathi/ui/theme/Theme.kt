package com.bulkpe.bharathi.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = RusticMaroon,
    onPrimary = Color.White,
    primaryContainer = GoldLight,
    onPrimaryContainer = MaroonDark,
    secondary = AntiqueGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5E6C8),
    onSecondaryContainer = MaroonDark,
    tertiary = DeepHeritageGreen,
    onTertiary = Color.White,
    tertiaryContainer = HeritageGreenLight,
    onTertiaryContainer = Color.White,
    background = AgedParchment,
    onBackground = MaroonDark,
    surface = ParchmentLight,
    onSurface = MaroonDark,
    surfaceVariant = Color(0xFFEDE3D0),
    onSurfaceVariant = Color(0xFF5D4E42),
    outline = AntiqueGold,
    outlineVariant = Color(0xFFD4C4A8),
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldLight,
    onPrimary = Color(0xFF1A1210),
    primaryContainer = RusticMaroon,
    onPrimaryContainer = AgedParchment,
    secondary = AntiqueGold,
    onSecondary = Color(0xFF1A1210),
    secondaryContainer = Color(0xFF4A3520),
    onSecondaryContainer = AgedParchment,
    tertiary = HeritageGreenLight,
    onTertiary = Color.White,
    tertiaryContainer = DeepHeritageGreen,
    onTertiaryContainer = AgedParchment,
    background = Color(0xFF1A1210),
    onBackground = AgedParchment,
    surface = Color(0xFF231A16),
    onSurface = AgedParchment,
    surfaceVariant = Color(0xFF3A2D25),
    onSurfaceVariant = Color(0xFFCDB9A5),
    outline = AntiqueGold.copy(alpha = 0.6f),
    outlineVariant = Color(0xFF4A3D33),
)

@Composable
fun BharathiTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = if (darkTheme) {
                Color(0xFF1A1210).toArgb()
            } else {
                RusticMaroon.toArgb()
            }
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BharathiTypography,
        content = content
    )
}
