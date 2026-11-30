// Implements the Gabay theme, forcing light color scheme always and ignoring system dark mode.
package com.pupbn.gabay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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
    darkTheme: Boolean = false, // Forced light theme always
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
