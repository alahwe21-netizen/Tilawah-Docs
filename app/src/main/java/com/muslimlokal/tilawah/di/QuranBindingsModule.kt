package com.muslimlokal.tilawah.di

import com.muslimlokal.tilawah.data.repository.QuranDebugRepositoryImpl
import com.muslimlokal.tilawah.data.repository.QuranDebugStatusRepositoryImpl
import com.muslimlokal.tilawah.data.repository.QuranIntegrityRepositoryImpl
import com.muslimlokal.tilawah.data.repository.QuranJuzRepositoryImpl
import com.muslimlokal.tilawah.data.repository.QuranManifestVersionProviderImpl
import com.muslimlokal.tilawah.data.repository.QuranStartupRepositoryImpl
import com.muslimlokal.tilawah.domain.repository.QuranDebugRepository
import com.muslimlokal.tilawah.domain.repository.QuranDebugStatusRepository
import com.muslimlokal.tilawah.domain.repository.QuranIntegrityRepository
import com.muslimlokal.tilawah.domain.repository.QuranJuzRepository
import com.muslimlokal.tilawah.domain.repository.QuranStartupRepository
import com.muslimlokal.tilawah.domain.usecase.quran.QuranManifestVersionProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class QuranBindingsModule {
    @Binds abstract fun bindIntegrity(impl: QuranIntegrityRepositoryImpl): QuranIntegrityRepository

    @Binds abstract fun bindStartup(impl: QuranStartupRepositoryImpl): QuranStartupRepository

    @Binds abstract fun bindManifestVersion(impl: QuranManifestVersionProviderImpl): QuranManifestVersionProvider

    @Binds abstract fun bindDebug(impl: QuranDebugRepositoryImpl): QuranDebugRepository

    @Binds abstract fun bindDebugStatus(impl: QuranDebugStatusRepositoryImpl): QuranDebugStatusRepository

    @Binds abstract fun bindJuz(impl: QuranJuzRepositoryImpl): QuranJuzRepository
}
