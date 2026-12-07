package com.muslimlokal.tilawah

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Entry point aplikasi.
 *
 * Konfigurasi Crashlytics dan WorkManager ditambahkan pada Minggu 5
 * setelah project Firebase tersedia (lihat README — setup manual).
 */
@HiltAndroidApp
class TilawahApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
