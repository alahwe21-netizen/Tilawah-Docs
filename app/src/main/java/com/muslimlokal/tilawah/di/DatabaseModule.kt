package com.muslimlokal.tilawah.di

import android.content.Context
import androidx.room.Room
import com.muslimlokal.tilawah.data.local.quran.QuranDatabase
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
    ): QuranDatabase = Room.databaseBuilder(context, QuranDatabase::class.java, "quran.db").build()
}
