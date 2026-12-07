package com.muslimlokal.tilawah.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Token warna adalah satu-satunya tempat nilai warna literal diizinkan.
// Nada: hijau lembut, krem hangat, kontras cukup untuk aksesibilitas.

private val GreenPrimary = Color(0xFF4F6F52)
private val GreenOnPrimary = Color(0xFFFFFFFF)
private val GreenPrimaryContainer = Color(0xFFD2E8D0)
private val GreenOnPrimaryContainer = Color(0xFF0C1F0D)

private val WarmSecondary = Color(0xFF7A6A58)
private val WarmOnSecondary = Color(0xFFFFFFFF)
private val WarmSecondaryContainer = Color(0xFFEFE2D0)
private val WarmOnSecondaryContainer = Color(0xFF2A2118)

private val CreamBackground = Color(0xFFFAF8F3)
private val InkOnBackground = Color(0xFF1B1C17)
private val CreamSurfaceVariant = Color(0xFFEEE9DE)
private val InkSurfaceVariant = Color(0xFF4B463C)
private val OutlineWarm = Color(0xFF7C776B)

internal val LightColorScheme =
    lightColorScheme(
        primary = GreenPrimary,
        onPrimary = GreenOnPrimary,
        primaryContainer = GreenPrimaryContainer,
        onPrimaryContainer = GreenOnPrimaryContainer,
        secondary = WarmSecondary,
        onSecondary = WarmOnSecondary,
        secondaryContainer = WarmSecondaryContainer,
        onSecondaryContainer = WarmOnSecondaryContainer,
        background = CreamBackground,
        onBackground = InkOnBackground,
        surface = CreamBackground,
        onSurface = InkOnBackground,
        surfaceVariant = CreamSurfaceVariant,
        onSurfaceVariant = InkSurfaceVariant,
        outline = OutlineWarm,
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
    )

internal val DarkColorScheme =
    darkColorScheme(
        primary = Color(0xFFA9C9A5),
        onPrimary = Color(0xFF16351A),
        primaryContainer = Color(0xFF354E38),
        onPrimaryContainer = Color(0xFFC5E6C1),
        secondary = Color(0xFFD8C6B2),
        onSecondary = Color(0xFF3C2E20),
        secondaryContainer = Color(0xFF544437),
        onSecondaryContainer = Color(0xFFF4E0CB),
        background = Color(0xFF12150F),
        onBackground = Color(0xFFE3E4DC),
        surface = Color(0xFF12150F),
        onSurface = Color(0xFFE3E4DC),
        surfaceVariant = Color(0xFF48453B),
        onSurfaceVariant = Color(0xFFCAC5B9),
        outline = Color(0xFF948F84),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
    )

internal val SepiaColorScheme =
    lightColorScheme(
        primary = Color(0xFF6B5B3E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF0E2C8),
        onPrimaryContainer = Color(0xFF241B0B),
        secondary = Color(0xFF7D6A4F),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEFE2C6),
        onSecondaryContainer = Color(0xFF2C2212),
        background = Color(0xFFF4ECD8),
        onBackground = Color(0xFF2B2316),
        surface = Color(0xFFFBF5E6),
        onSurface = Color(0xFF2B2316),
        surfaceVariant = Color(0xFFEDE2C9),
        onSurfaceVariant = Color(0xFF4F4632),
        outline = Color(0xFF8A7D63),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
    )
