package com.example.ui.theme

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

private val RfofDarkColorScheme = darkColorScheme(
    primary = CyanNeonPrimary,
    onPrimary = SlateDark950,
    primaryContainer = CyanNeonDark,
    onPrimaryContainer = CyanNeonLight,
    secondary = EmeraldAccent,
    onSecondary = SlateDark950,
    secondaryContainer = SlateDark800,
    onSecondaryContainer = EmeraldLight,
    tertiary = GoldAdmin,
    onTertiary = SlateDark950,
    tertiaryContainer = SlateDark800,
    onTertiaryContainer = GoldLight,
    background = SlateDark950,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = SlateDark700,
    error = RoseAlert,
    onError = TextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve bespoke RFOF brand aesthetic
    content: @Composable () -> Unit
) {
    val colorScheme = RfofDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = SlateDark950.toArgb()
                window.navigationBarColor = SlateDark950.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
