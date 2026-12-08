package com.muslimlokal.tilawah.domain.usecase.quran

import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.model.quran.QuranDebugStatus
import com.muslimlokal.tilawah.domain.repository.QuranDebugStatusRepository
import javax.inject.Inject

class GetQuranDebugStatusUseCase
    @Inject
    constructor(
        private val repository: QuranDebugStatusRepository,
    ) {
        suspend operator fun invoke(): AppResult<QuranDebugStatus> = repository.getStatus()
    }
