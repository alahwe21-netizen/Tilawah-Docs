package com.muslimlokal.tilawah.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.muslimlokal.tilawah.R

/**
 * Tipografi dasar. Font Amiri Quran ditambahkan pada Minggu 2 (ROADMAP 2.7);
 * sampai saat itu gaya Arab memakai serif sistem.
 */
val TilawahTypography =
    Typography(
        headlineLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 26.sp,
                lineHeight = 34.sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 22.sp,
                lineHeight = 30.sp,
            ),
        bodyLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 17.sp,
                lineHeight = 26.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 15.sp,
                lineHeight = 23.sp,
            ),
        labelLarge =
            TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontSize = 15.sp,
                lineHeight = 20.sp,
            ),
    )

/**
 * Gaya untuk teks Arab Quran. Tanpa letterSpacing agar sambungan huruf tidak rusak.
 * Rendering tetap hanya lewat `ArabicText` (Minggu 2).
 */
val QuranArabicTextStyle =
    TextStyle(
        fontFamily = FontFamily(Font(R.font.amiri_quran)),
        fontSize = 28.sp,
        lineHeight = 48.sp,
    )
