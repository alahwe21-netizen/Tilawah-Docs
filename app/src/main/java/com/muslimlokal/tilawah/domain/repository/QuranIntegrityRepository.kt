package com.muslimlokal.tilawah.domain.repository

import com.muslimlokal.tilawah.core.common.AppResult

interface QuranIntegrityRepository {
    suspend fun verify(): AppResult<Unit>
}
