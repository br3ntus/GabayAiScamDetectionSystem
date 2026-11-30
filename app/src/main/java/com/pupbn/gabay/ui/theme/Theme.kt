// Implements the Gabay theme with custom high-contrast color scheme and typography.
package com.pupbn.gabay.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = GabayPrimaryBlue,
    secondary = GabaySupportYellow,
    tertiary = GabayAlertPink,
    background = GabayTextNavy,
    surface = GabayTextNavy,
    onPrimary = Color.White,
    onSecondary = GabayTextNavy,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = GabayPrimaryBlue,
    secondary = GabaySupportYellow,
    tertiary = GabayAlertPink,
    background = GabayBackgroundBlue,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = GabayTextNavy,
    onBackground = GabayTextNavy,
    onSurface = GabayTextNavy
)

@Composable
fun GabayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Default false to enforce high-contrast Gabay palette
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) androidx.compose.material3.dynamicDarkColorScheme(context) else androidx.compose.material3.dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
