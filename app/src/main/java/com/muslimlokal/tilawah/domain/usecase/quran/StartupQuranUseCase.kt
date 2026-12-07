package com.muslimlokal.tilawah.domain.usecase.quran

import com.muslimlokal.tilawah.core.common.AppError
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.flatMap
import com.muslimlokal.tilawah.domain.repository.QuranStartupRepository
import javax.inject.Inject

sealed interface StartupQuranResult {
    data object Ready : StartupQuranResult

    data class IntegrityError(
        val error: AppError.DataCorrupt,
    ) : StartupQuranResult
}

class StartupQuranUseCase
    @Inject
    constructor(
        private val startupRepository: QuranStartupRepository,
        private val verifier: VerifyQuranIntegrityUseCase,
        private val manifestVersion: QuranManifestVersionProvider,
    ) {
        suspend operator fun invoke(): AppResult<StartupQuranResult> =
            manifestVersion.schemaVersion().flatMap { version ->
                importIfNeeded(version).flatMap {
                    verificationResult(verifier())
                }
            }

        private suspend fun importIfNeeded(version: Int): AppResult<Unit> {
            val importedVersion = startupRepository.importedVersion()
            val isDatabaseEmpty = startupRepository.isDatabaseEmpty()
            return importedVersion.flatMap { currentVersion ->
                isDatabaseEmpty.flatMap { isEmpty ->
                    if (currentVersion != version || isEmpty) {
                        startupRepository.importQuran().flatMap {
                            startupRepository.markImported(version)
                        }
                    } else {
                        AppResult.Success(Unit)
                    }
                }
            }
        }

        private fun verificationResult(result: AppResult<Unit>): AppResult<StartupQuranResult> =
            when (result) {
                is AppResult.Success -> AppResult.Success(StartupQuranResult.Ready)
                is AppResult.Failure -> verificationFailure(result.error)
            }

        private fun verificationFailure(error: AppError): AppResult<StartupQuranResult> {
            val dataError = error as? AppError.DataCorrupt ?: AppError.DataCorrupt("verifikasi gagal")
            return AppResult.Success(StartupQuranResult.IntegrityError(dataError))
        }
    }

interface QuranManifestVersionProvider {
    suspend fun schemaVersion(): AppResult<Int>
}
