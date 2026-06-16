package com.koreminds.djezzywallet.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = DjezzyRed,
    onPrimary = Color.White,
    primaryContainer = DjezzyRedSoft,
    onPrimaryContainer = DjezzyRedDeep,
    secondary = NavyBlue,
    onSecondary = Color.White,
    tertiary = SuccessGreen,
    onTertiary = Color.White,
    tertiaryContainer = SuccessGreenSoft,
    onTertiaryContainer = SuccessGreen,
    background = Paper,
    onBackground = Ink,
    surface = SurfaceLight,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1EFEA),
    onSurfaceVariant = Ink2,
    outline = LineLight,
    outlineVariant = LineLight,
)

private val DarkColors = darkColorScheme(
    primary = DjezzyRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0E10),
    onPrimaryContainer = DjezzyRedSoft,
    secondary = Color(0xFF6FA8DC),
    onSecondary = Color.Black,
    tertiary = SuccessGreen,
    onTertiary = Color.Black,
    background = PaperDark,
    onBackground = Color(0xFFE4E4E7),
    surface = SurfaceDark,
    onSurface = Color(0xFFE4E4E7),
    surfaceVariant = Color(0xFF24272B),
    onSurfaceVariant = Color(0xFFB0B5BA),
    outline = LineDark,
    outlineVariant = LineDark,
)

@Composable
fun DjezzyWalletTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colors,
        typography = DjezzyTypography,
        content = content
    )
}
