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
    primary = RosePrimary,
    onPrimary = CardBackground,
    primaryContainer = RoseSoft,
    onPrimaryContainer = RoseDark,
    secondary = PeachAccent,
    onSecondary = CardBackground,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = RoseSoft,
    onSurfaceVariant = TextSecondary,
    outlineVariant = DividerColor,
    error = RedAlert,
    onError = CardBackground
)

private val DarkColorScheme = darkColorScheme(
    primary = RoseLight,
    onPrimary = DarkSurfaceBackground,
    primaryContainer = DarkRoseSoft,
    onPrimaryContainer = RoseLight,
    secondary = PeachAccent,
    onSecondary = DarkSurfaceBackground,
    background = DarkSurfaceBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkRoseSoft,
    onSurfaceVariant = DarkTextSecondary,
    outlineVariant = Color(0xFF4A3F43),
    error = RedAlert,
    onError = CardBackground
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
