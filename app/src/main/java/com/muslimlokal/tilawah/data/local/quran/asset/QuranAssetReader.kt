package com.muslimlokal.tilawah.data.local.quran.asset

import android.content.Context
import com.muslimlokal.tilawah.core.common.AppError
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.runCatchingApp
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import javax.inject.Inject

class QuranAssetReader
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val manifestProvider: QuranManifestProvider,
    ) {
        fun read(): AppResult<QuranAssetBundle> =
            runCatchingApp {
                val manifest = manifestProvider.get()
                val bytesByName =
                    manifest.files.associate { entry ->
                        val bytes = context.assets.open("quran/${entry.name}").use { it.readBytes() }
                        val actual = sha256(bytes)
                        check(actual == entry.sha256) { "checksum asset ${entry.name}" }
                        entry.name to bytes
                    }
                QuranAssetBundle(
                    manifest = manifest,
                    surahs = decode(bytesByName, "surahs.json"),
                    uthmani = decode(bytesByName, "quran-uthmani.json"),
                    simpleClean = decode(bytesByName, "quran-simple-clean.json"),
                    translations = decode(bytesByName, "id.indonesian.json"),
                    metadata = context.assets.open(METADATA_ASSET).use { metadataReader.read(it) },
                )
            }.let { result ->
                when (result) {
                    is AppResult.Success -> result
                    is AppResult.Failure -> AppResult.Failure(AppError.DataCorrupt(result.error.toString()))
                }
            }

        private inline fun <reified T> decode(
            bytes: Map<String, ByteArray>,
            name: String,
        ): T = json.decodeFromString(requireNotNull(bytes[name]) { "asset $name tidak terdaftar" }.toString(Charsets.UTF_8))

        private fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        private companion object {
            private val json = Json { ignoreUnknownKeys = false }
            private const val METADATA_ASSET = "quran/quran-data.xml"
        }

        private val metadataReader = QuranMetadataReader()
    }

data class QuranAssetBundle(
    val manifest: QuranManifest,
    val surahs: List<SurahAsset>,
    val uthmani: List<QuranAyahAsset>,
    val simpleClean: List<QuranAyahAsset>,
    val translations: List<QuranAyahAsset>,
    val metadata: QuranMetadata,
)
