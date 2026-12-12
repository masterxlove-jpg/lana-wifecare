package com.lana.wifecare.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = LanaRuby,
    onPrimary = LanaIvory,
    primaryContainer = LanaBlush,
    onPrimaryContainer = LanaBurgundy,
    secondary = LanaRose,
    onSecondary = LanaIvory,
    background = LanaIvory,
    onBackground = LanaCharcoal,
    surface = CardBackground,
    onSurface = LanaCharcoal,
    surfaceVariant = LanaBlush,
    onSurfaceVariant = LanaMuted,
    outline = RoseBorder,
    outlineVariant = DividerColor,
    error = RedAlert,
    onError = LanaIvory
)

private val DarkColorScheme = darkColorScheme(
    primary = LanaPeach,
    onPrimary = LanaBurgundy,
    primaryContainer = DarkRoseSoft,
    onPrimaryContainer = LanaPeach,
    secondary = LanaRose,
    onSecondary = LanaIvory,
    background = DarkSurfaceBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkRoseSoft,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF725A63),
    outlineVariant = Color(0xFF4A3F43),
    error = RedAlert,
    onError = LanaIvory
)

@Composable
fun WifeCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
