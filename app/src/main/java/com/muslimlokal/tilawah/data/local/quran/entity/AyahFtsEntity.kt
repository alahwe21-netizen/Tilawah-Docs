package com.muslimlokal.tilawah.data.local.quran.entity

import androidx.room.Entity
import androidx.room.Fts4

@Fts4
@Entity(tableName = "ayahs_fts")
data class AyahFtsEntity(
    val surah: Int,
    val ayah: Int,
    val textSimpleClean: String,
    val textTranslation: String,
)
