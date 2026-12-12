package com.muslimlokal.tilawah.data.local.quran

import androidx.room.withTransaction
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.DispatcherProvider
import com.muslimlokal.tilawah.core.common.runCatchingApp
import com.muslimlokal.tilawah.data.local.quran.asset.QuranAssetReader
import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import com.muslimlokal.tilawah.data.local.quran.entity.AyahFtsEntity
import com.muslimlokal.tilawah.data.local.quran.entity.SurahEntity
import com.muslimlokal.tilawah.data.local.quran.entity.TranslationEntity
import kotlinx.coroutines.withContext
import javax.inject.Inject

class QuranImporter
    @Inject
    constructor(
        private val database: QuranDatabase,
        private val assetReader: QuranAssetReader,
        private val dispatchers: DispatcherProvider,
    ) {
        suspend fun importQuran(): AppResult<Unit> =
            withContext(dispatchers.io) {
                assetReader.read().let { assetsResult ->
                    when (assetsResult) {
                        is AppResult.Failure -> {
                            assetsResult
                        }

                        is AppResult.Success -> {
                            runCatchingApp {
                                val assets = assetsResult.data
                                val simpleByKey = assets.simpleClean.associateBy { it.s to it.a }
                                val translationsByKey = assets.translations.associateBy { it.s to it.a }
                                check(assets.uthmani.size == assets.manifest.counts.ayah)
                                check(assets.surahs.size == assets.manifest.counts.surah)
                                check(simpleByKey.size == assets.uthmani.size)
                                check(translationsByKey.size == assets.uthmani.size)

                                val ayahs =
                                    assets.uthmani.map { row ->
                                        val key = row.s to row.a
                                        val simple = requireNotNull(simpleByKey[key]) { "simple-clean ${row.s}:${row.a}" }
                                        val location = assets.metadata.location(row.s, row.a)
                                        check(location.juz in 1..30) { "juz tidak valid ${row.s}:${row.a}" }
                                        check(location.halaman in 1..604) { "halaman tidak valid ${row.s}:${row.a}" }
                                        AyahEntity(
                                            surah = row.s,
                                            ayah = row.a,
                                            textUthmani = row.t,
                                            textSimpleClean = simple.t,
                                            bismillah = row.b,
                                            juz = location.juz,
                                            halaman = location.halaman,
                                        )
                                    }
                                check(ayahs.map { it.juz }.distinct().sorted() == (1..30).toList())
                                check(ayahs.all { it.juz in 1..30 && it.halaman in 1..604 })
                                val translations =
                                    assets.translations.map { row ->
                                        TranslationEntity(row.s, row.a, LANGUAGE_ID, row.t)
                                    }
                                val fts =
                                    assets.simpleClean.map { row ->
                                        val translation =
                                            requireNotNull(translationsByKey[row.s to row.a]) {
                                                "translation ${row.s}:${row.a}"
                                            }
                                        AyahFtsEntity(row.s, row.a, row.t, translation.t)
                                    }
                                val surahs =
                                    assets.surahs.map { row ->
                                        SurahEntity(row.id, row.nameArabic, row.ayahCount)
                                    }
                                database.withTransaction {
                                    database.ayahFtsDao().deleteAll()
                                    database.translationDao().deleteAll()
                                    database.ayahDao().deleteAll()
                                    database.surahDao().deleteAll()
                                    database.surahDao().insertAll(surahs)
                                    database.ayahDao().insertAll(ayahs)
                                    database.translationDao().insertAll(translations)
                                    database.ayahFtsDao().insertAll(fts)
                                }
                            }
                        }
                    }
                }
            }

        private companion object {
            private const val LANGUAGE_ID = "id.indonesian"
        }
    }
