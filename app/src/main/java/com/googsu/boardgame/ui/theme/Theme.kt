package com.googsu.boardgame.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Shapes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = Mint, onPrimary = Ink, primaryContainer = Pine, onPrimaryContainer = Cream,
    secondary = Mint, secondaryContainer = Pine, onSecondaryContainer = Cream,
    tertiary = Gold, onTertiary = Ink, background = Color(0xFF0D1D1B), onBackground = Cream,
    surface = Color(0xFF192E2B), onSurface = Cream,
    surfaceVariant = Color(0xFF233B36), onSurfaceVariant = Color(0xFFC1D6CC),
    outline = Color(0xFF91ADA4)
)

private val LightColorScheme = lightColorScheme(
    primary = Pine, onPrimary = Color.White, primaryContainer = Color(0xFFCBF1E1), onPrimaryContainer = Ink,
    secondary = Pine, secondaryContainer = Mint, onSecondaryContainer = Ink,
    tertiary = Color(0xFF905600), onTertiary = Color.White, background = Cream, onBackground = Ink,
    surface = Color.White, onSurface = Ink, surfaceVariant = Color(0xFFE4EDE7),
    onSurfaceVariant = Color(0xFF48635A), outline = Color(0xFF748A81)
)

@Composable
fun BoardgameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes(medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(24.dp)),
        content = content
    )
}