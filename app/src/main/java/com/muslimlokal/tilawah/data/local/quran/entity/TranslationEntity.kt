package com.muslimlokal.tilawah.data.local.quran.entity

import androidx.room.Entity

@Entity(tableName = "translations", primaryKeys = ["surah", "ayah", "language"])
data class TranslationEntity(
    val surah: Int,
    val ayah: Int,
    val language: String,
    val text: String,
)
