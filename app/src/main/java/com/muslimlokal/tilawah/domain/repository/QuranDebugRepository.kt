package com.muslimlokal.tilawah.domain.repository

import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.model.quran.DebugAyah

interface QuranDebugRepository {
    suspend fun getAyahs(references: List<Pair<Int, Int>>): AppResult<List<DebugAyah>>
}
