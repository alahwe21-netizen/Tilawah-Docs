package com.muslimlokal.tilawah.domain.repository

import com.muslimlokal.tilawah.domain.model.quran.QuranReaderAyah
import kotlinx.coroutines.flow.Flow

interface QuranJuzRepository {
    fun observeJuzList(): Flow<List<Int>>

    fun observeAyahsByJuz(juz: Int): Flow<List<QuranReaderAyah>>

    fun observeAyahsBySurah(surah: Int): Flow<List<QuranReaderAyah>>
}
