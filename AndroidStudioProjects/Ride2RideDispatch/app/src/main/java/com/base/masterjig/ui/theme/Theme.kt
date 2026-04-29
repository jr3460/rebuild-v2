package com.base.masterjig.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = TrafficGreen,
    secondary = PureWhite,
    tertiary = HighContrastGray,
    background = PureBlack,
    surface = PureBlack,
    onPrimary = PureBlack,
    onSecondary = PureBlack,
    onTertiary = PureWhite,
    onBackground = PureWhite,
    onSurface = PureWhite,
    error = TrafficRed
)

private val LightColorScheme = lightColorScheme(
    primary = TrafficGreen,
    secondary = PureWhite,
    tertiary = HighContrastGray,
    background = PureWhite,
    surface = PureWhite,
    onPrimary = PureBlack,
    onSecondary = PureBlack,
    onTertiary = PureBlack,
    onBackground = PureBlack,
    onSurface = PureBlack,
    error = TrafficRed
)

/**
 * Renamed to BaseTheme to match MainActivity call
 */
@Composable
fun BaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}