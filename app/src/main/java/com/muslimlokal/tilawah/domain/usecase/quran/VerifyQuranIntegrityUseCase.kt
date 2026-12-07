package com.muslimlokal.tilawah.domain.usecase.quran

import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.repository.QuranIntegrityRepository
import javax.inject.Inject

class VerifyQuranIntegrityUseCase
    @Inject
    constructor(
        private val repository: QuranIntegrityRepository,
    ) {
        suspend operator fun invoke(): AppResult<Unit> = repository.verify()
    }
