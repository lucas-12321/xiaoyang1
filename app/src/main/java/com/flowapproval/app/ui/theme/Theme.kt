package com.flowapproval.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Blue700,
    onPrimary = Grey50,
    primaryContainer = Blue200,
    secondary = Green500,
    error = Red500,
    background = Grey50,
    surface = Grey50,
    surfaceVariant = Grey100,
    onBackground = Grey900,
    onSurface = Grey900,
    onSurfaceVariant = Grey800,
    outline = Grey200
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue200,
    onPrimary = Grey900,
    primaryContainer = Blue700,
    secondary = Green500,
    error = Red500,
    background = Grey900,
    surface = Grey800,
    surfaceVariant = Grey800,
    onBackground = Grey50,
    onSurface = Grey50,
    onSurfaceVariant = Grey200,
    outline = Grey800
)

@Composable
fun FlowApprovalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
