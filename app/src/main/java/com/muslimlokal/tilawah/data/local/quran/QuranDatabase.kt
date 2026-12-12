package com.muslimlokal.tilawah.data.local.quran

import androidx.room.Database
import androidx.room.RoomDatabase
import com.muslimlokal.tilawah.data.local.quran.dao.AyahDao
import com.muslimlokal.tilawah.data.local.quran.dao.AyahFtsDao
import com.muslimlokal.tilawah.data.local.quran.dao.SurahDao
import com.muslimlokal.tilawah.data.local.quran.dao.TranslationDao
import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import com.muslimlokal.tilawah.data.local.quran.entity.AyahFtsEntity
import com.muslimlokal.tilawah.data.local.quran.entity.SurahEntity
import com.muslimlokal.tilawah.data.local.quran.entity.TranslationEntity

@Database(
    entities = [SurahEntity::class, AyahEntity::class, TranslationEntity::class, AyahFtsEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun surahDao(): SurahDao

    abstract fun ayahDao(): AyahDao

    abstract fun translationDao(): TranslationDao

    abstract fun ayahFtsDao(): AyahFtsDao
}
