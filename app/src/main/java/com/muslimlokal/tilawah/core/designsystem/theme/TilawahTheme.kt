package com.muslimlokal.tilawah.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun TilawahTheme(
    themeMode: TilawahThemeMode = defaultThemeMode(),
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when (themeMode) {
            TilawahThemeMode.Light -> LightColorScheme
            TilawahThemeMode.Dark -> DarkColorScheme
            TilawahThemeMode.Sepia -> SepiaColorScheme
        }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            WindowCompat
                .getInsetsController(activity.window, view)
                .isAppearanceLightStatusBars = themeMode != TilawahThemeMode.Dark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TilawahTypography,
        shapes = TilawahShapes,
        content = content,
    )
}

@Composable
private fun defaultThemeMode(): TilawahThemeMode = if (isSystemInDarkTheme()) TilawahThemeMode.Dark else TilawahThemeMode.Light
