package com.muslimlokal.tilawah.data.local.quran.asset

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.json.Json
import java.io.InputStream
import javax.inject.Inject

class QuranManifestProvider
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        fun get(): QuranManifest =
            context.assets.open(MANIFEST_PATH).use { stream ->
                json.decodeFromString(QuranManifest.serializer(), stream.readUtf8())
            }

        private fun InputStream.readUtf8(): String = bufferedReader(Charsets.UTF_8).use { it.readText() }

        private companion object {
            private const val MANIFEST_PATH = "quran/manifest.json"
            private val json = Json { ignoreUnknownKeys = false }
        }
    }
