package com.muslimlokal.tilawah.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.DispatcherProvider
import com.muslimlokal.tilawah.core.common.runCatchingApp
import com.muslimlokal.tilawah.data.local.quran.QuranDatabase
import com.muslimlokal.tilawah.data.local.quran.QuranImporter
import com.muslimlokal.tilawah.data.local.quran.QuranIntegrityVerifier
import com.muslimlokal.tilawah.data.local.quran.asset.QuranManifestProvider
import com.muslimlokal.tilawah.domain.model.quran.DebugAyah
import com.muslimlokal.tilawah.domain.model.quran.QuranReaderAyah
import com.muslimlokal.tilawah.domain.model.quran.QuranDebugStatus
import com.muslimlokal.tilawah.domain.repository.QuranDebugRepository
import com.muslimlokal.tilawah.domain.repository.QuranDebugStatusRepository
import com.muslimlokal.tilawah.domain.repository.QuranIntegrityRepository
import com.muslimlokal.tilawah.domain.repository.QuranJuzRepository
import com.muslimlokal.tilawah.domain.repository.QuranStartupRepository
import com.muslimlokal.tilawah.domain.usecase.quran.QuranManifestVersionProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QuranIntegrityRepositoryImpl
    @Inject
    constructor(
        private val verifier: QuranIntegrityVerifier,
    ) : QuranIntegrityRepository {
        override suspend fun verify(): AppResult<Unit> = verifier.verify()
    }

class QuranStartupRepositoryImpl
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
        private val importer: QuranImporter,
        private val database: QuranDatabase,
        private val dispatchers: DispatcherProvider,
    ) : QuranStartupRepository {
        override suspend fun importedVersion(): AppResult<Int?> =
            withContext(dispatchers.io) {
                runCatchingApp { dataStore.data.first()[QURAN_IMPORTED_VERSION] }
            }

        override suspend fun isDatabaseEmpty(): AppResult<Boolean> =
            withContext(dispatchers.io) {
                runCatchingApp {
                    database.surahDao().count() == 0 || database.ayahDao().count() == 0
                }
            }

        override suspend fun importQuran(): AppResult<Unit> = importer.importQuran()

        override suspend fun markImported(version: Int): AppResult<Unit> =
            withContext(dispatchers.io) {
                runCatchingApp {
                    dataStore.edit { it[QURAN_IMPORTED_VERSION] = version }
                    Unit
                }
            }

        private companion object {
            val QURAN_IMPORTED_VERSION = intPreferencesKey("quranImportedVersion")
        }
    }

class QuranManifestVersionProviderImpl
    @Inject
    constructor(
        private val provider: QuranManifestProvider,
        private val dispatchers: DispatcherProvider,
    ) : QuranManifestVersionProvider {
        override suspend fun schemaVersion(): AppResult<Int> =
            withContext(dispatchers.io) {
                runCatchingApp { provider.get().schemaVersion }
            }
    }

class QuranDebugRepositoryImpl
    @Inject
    constructor(
        private val database: QuranDatabase,
        private val dispatchers: DispatcherProvider,
    ) : QuranDebugRepository {
        override suspend fun getAyahs(references: List<Pair<Int, Int>>): AppResult<List<DebugAyah>> =
            withContext(dispatchers.io) {
                runCatchingApp {
                    references.map { (surah, ayah) ->
                        val row =
                            database.ayahDao().find(surah, ayah)
                                ?: error("ayah tidak ditemukan")
                        DebugAyah(row.surah, row.ayah, row.textUthmani.sanitizeArabicTextForRender())
                    }
                }
            }
    }

class QuranJuzRepositoryImpl
    @Inject
    constructor(
        private val database: QuranDatabase,
    ) : QuranJuzRepository {
        override fun observeJuzList() = database.ayahDao().observeJuzList()

        override fun observeAyahsByJuz(juz: Int) =
            database.ayahDao().observeByJuz(juz).map { rows -> rows.map { it.toReaderAyah() } }

        override fun observeAyahsBySurah(surah: Int) =
            database.ayahDao().observeBySurah(surah).map { rows -> rows.map { it.toReaderAyah() } }

        private fun com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity.toReaderAyah() =
            QuranReaderAyah(surah = surah, ayah = ayah, textUthmani = textUthmani)
    }

private fun String.sanitizeArabicTextForRender(): String =
    buildString(length) {
        var index = 0
        while (index < this@sanitizeArabicTextForRender.length) {
            val codePoint = this@sanitizeArabicTextForRender.codePointAt(index)
            if (codePoint !in INVISIBLE_LAYOUT_CODE_POINTS) {
                appendCodePoint(codePoint)
            }
            index += Character.charCount(codePoint)
        }
    }

private val INVISIBLE_LAYOUT_CODE_POINTS =
    setOf(
        0x200B,
        0x200C,
        0x200D,
        0x200E,
        0x200F,
        0x2060,
        0xFEFF,
    )

class QuranDebugStatusRepositoryImpl
    @Inject
    constructor(
        private val database: QuranDatabase,
        private val verifier: QuranIntegrityVerifier,
        private val manifestProvider: QuranManifestProvider,
        private val dispatchers: DispatcherProvider,
    ) : QuranDebugStatusRepository {
        override suspend fun getStatus(): AppResult<QuranDebugStatus> =
            withContext(dispatchers.io) {
                runCatchingApp {
                    val manifest = manifestProvider.get()
                    val integrity = verifier.verify()
                    QuranDebugStatus(
                        surahCount = database.surahDao().count(),
                        ayahCount = database.ayahDao().count(),
                        expectedSurahCount = manifest.counts.surah,
                        expectedAyahCount = manifest.counts.ayah,
                        schemaVersion = manifest.schemaVersion,
                        isIntegrityPassed = integrity is AppResult.Success,
                    )
                }
            }
    }
