package org.ride2ride.ride2ridedispatch.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryYellow,
    background = BackgroundBlack,
    surface = SurfaceDarkGray,
    onPrimary = BackgroundBlack,
    onBackground = TextWhite,
    onSurface = TextWhite,
    error = AlertRed
)

@Composable
fun Ride2RideDispatchTheme(
    darkTheme: Boolean = true, // Forced dark mode for tactical night driving
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SimplicityTypography,
        content = content
    )
}