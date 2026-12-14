package com.roy.ngong.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.roy.ngong.platform.platformDynamicColorScheme

private val DarkColorScheme = darkColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    secondary = BrandRed,
    onSecondary = Color.White,
    // Tinted brand red for chips, steppers, segmented buttons (Material's default is purple).
    inversePrimary = Color(0xFFC62828), // snackbar button text (on a light snackbar)
    secondaryContainer = Color(0xFF5C1F1F),
    onSecondaryContainer = Color(0xFFFFDAD6),
    primaryContainer = Color(0xFF5C1F1F),
    onPrimaryContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = OnDark,
    surface = DarkSurface,
    onSurface = OnDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = OnDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    secondary = BrandRed,
    onSecondary = Color.White,
    inversePrimary = Color(0xFFFFB4AB), // snackbar button text (on a dark snackbar)
    secondaryContainer = Color(0xFFFFDAD6),
    onSecondaryContainer = Color(0xFF410002),
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    background = LightBackground,
    onBackground = OnLight,
    surface = LightSurface,
    onSurface = OnLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnLight
)

@Composable
fun NGONGTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color (Material You) is available on Android 12+, but it would
    // override the church's brand red with a color derived from the user's
    // wallpaper. Defaulting this off keeps the brand consistent; flip it to
    // true only if per-user theming matters more than brand consistency here.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Wallpaper colors only exist on Android 12+; elsewhere this falls back to the brand colors.
    val dynamicScheme = if (dynamicColor) platformDynamicColorScheme(darkTheme) else null
    val colorScheme = when {
        dynamicScheme != null -> dynamicScheme
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}