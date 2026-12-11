package com.muslimlokal.tilawah.di

import android.content.Context
import com.muslimlokal.tilawah.data.local.quran.asset.QuranManifestProvider
import com.muslimlokal.tilawah.data.local.quran.asset.TanzilPageIndex
import com.muslimlokal.tilawah.domain.model.quran.PageIndex
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.security.MessageDigest
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object QuranPageIndexModule {
    @Provides
    @Singleton
    fun provideQuranPageIndex(
        @ApplicationContext context: Context,
        manifestProvider: QuranManifestProvider,
    ): PageIndex {
        val manifest = manifestProvider.get()
        val metadata = manifest.pageIndex
        val file = manifest.files.single { it.name == metadata.fileName }
        val bytes = context.assets.open("quran/${metadata.fileName}").use { it.readBytes() }
        check(sha256(bytes) == file.sha256) { "Checksum mismatch for ${metadata.fileName}" }
        return TanzilPageIndex.fromXml(
            input = bytes.inputStream(),
            expectedPageCount = metadata.pageCount,
            expectedVerseCount = manifest.counts.ayah,
        )
    }

    private fun sha256(bytes: ByteArray): String = MessageDigest
        .getInstance("SHA-256")
        .digest(bytes)
        .joinToString("") { "%02x".format(it) }
}
