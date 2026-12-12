package com.muslimlokal.tilawah.data.local.quran.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "ayahs",
    primaryKeys = ["surah", "ayah"],
    indices = [Index(value = ["surah", "ayah"]), Index(value = ["juz"]), Index(value = ["halaman"])],
)
data class AyahEntity(
    val surah: Int,
    val ayah: Int,
    val textUthmani: String,
    val textSimpleClean: String,
    val bismillah: String? = null,
    val juz: Int = 0,
    val halaman: Int = 0,
)
