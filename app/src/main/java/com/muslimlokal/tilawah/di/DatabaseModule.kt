package com.muslimlokal.tilawah.di

import android.content.Context
import androidx.room.Room
import com.muslimlokal.tilawah.data.local.quran.QuranDatabase
import com.muslimlokal.tilawah.data.local.quran.dao.AyahDao
import com.muslimlokal.tilawah.data.local.quran.dao.AyahFtsDao
import com.muslimlokal.tilawah.data.local.quran.dao.SurahDao
import com.muslimlokal.tilawah.data.local.quran.dao.TranslationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideQuranDatabase(
        @ApplicationContext context: Context,
    ): QuranDatabase =
        Room.databaseBuilder(context, QuranDatabase::class.java, "quran.db")
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    fun provideSurahDao(database: QuranDatabase): SurahDao = database.surahDao()

    @Provides
    fun provideAyahDao(database: QuranDatabase): AyahDao = database.ayahDao()

    @Provides
    fun provideTranslationDao(database: QuranDatabase): TranslationDao = database.translationDao()

    @Provides
    fun provideAyahFtsDao(database: QuranDatabase): AyahFtsDao = database.ayahFtsDao()
}
