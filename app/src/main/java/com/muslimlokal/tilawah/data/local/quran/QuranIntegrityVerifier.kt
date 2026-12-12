package com.muslimlokal.tilawah.data.local.quran

import com.muslimlokal.tilawah.core.common.AppError
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.DispatcherProvider
import com.muslimlokal.tilawah.core.common.runCatchingApp
import com.muslimlokal.tilawah.data.local.quran.asset.QuranManifestProvider
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QuranIntegrityVerifier
    @Inject
    constructor(
        private val ayahDao: com.muslimlokal.tilawah.data.local.quran.dao.AyahDao,
        private val surahDao: com.muslimlokal.tilawah.data.local.quran.dao.SurahDao,
        private val manifestProvider: QuranManifestProvider,
        private val dispatchers: DispatcherProvider,
    ) {
        suspend fun verify(): AppResult<Unit> =
            withContext(dispatchers.io) {
                runCatchingApp {
                    val manifest = manifestProvider.get()
                    val surahCount = surahDao.count()
                    val ayahCount = ayahDao.count()
                    check(surahCount == manifest.counts.surah) { "jumlah surah $surahCount" }
                    check(ayahCount == manifest.counts.ayah) { "jumlah ayat $ayahCount" }
                    if (manifest.counts.surah == EXPECTED_SURAH_COUNT && manifest.counts.ayah == EXPECTED_AYAH_COUNT) {
                        check(ayahDao.countJuz() == 30) { "jumlah juz ${ayahDao.countJuz()}" }
                        check(ayahDao.countInvalidJuz() == 0) { "ada juz invalid" }
                        check(ayahDao.countInvalidHalaman() == 0) { "ada halaman invalid" }
                    }
                    val actual = QuranCanonicalHash.of(ayahDao.getAllOrderedForHash())
                    check(actual == manifest.contentHash) { "contentHash tidak cocok" }
                }.let { result ->
                    when (result) {
                        is AppResult.Success -> result
                        is AppResult.Failure -> AppResult.Failure(AppError.DataCorrupt(result.error.toString()))
                    }
                }
            }

        private companion object {
            private const val EXPECTED_SURAH_COUNT = 114
            private const val EXPECTED_AYAH_COUNT = 6236
        }
    }
