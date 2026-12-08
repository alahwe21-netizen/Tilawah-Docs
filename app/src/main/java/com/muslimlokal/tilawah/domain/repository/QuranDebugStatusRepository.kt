package com.muslimlokal.tilawah.domain.repository

import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.model.quran.QuranDebugStatus

interface QuranDebugStatusRepository {
    suspend fun getStatus(): AppResult<QuranDebugStatus>
}
