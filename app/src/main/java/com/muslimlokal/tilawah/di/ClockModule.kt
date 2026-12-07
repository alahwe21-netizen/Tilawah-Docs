package com.muslimlokal.tilawah.di

import com.muslimlokal.tilawah.core.common.Clock
import com.muslimlokal.tilawah.core.common.DefaultClock
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ClockModule {
    @Binds
    @Singleton
    abstract fun bindClock(impl: DefaultClock): Clock
}
