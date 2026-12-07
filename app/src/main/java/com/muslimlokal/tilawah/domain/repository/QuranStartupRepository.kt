package com.muslimlokal.tilawah.domain.repository

import com.muslimlokal.tilawah.core.common.AppResult

interface QuranStartupRepository {
    suspend fun importedVersion(): AppResult<Int?>

    suspend fun isDatabaseEmpty(): AppResult<Boolean>

    suspend fun importQuran(): AppResult<Unit>

    suspend fun markImported(version: Int): AppResult<Unit>
}
