package com.muslimlokal.tilawah.core.common

import android.database.sqlite.SQLiteException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Memetakan exception teknis ke [AppError] domain.
 *
 * Pemetaan [com.google.firebase.functions.FirebaseFunctionsException] ditambahkan pada Minggu 5
 * bersamaan dengan dependensi Firebase Functions (tidak ada di daftar ROADMAP 1.2).
 */
object ErrorMapper {
    fun map(throwable: Throwable): AppError =
        when (throwable) {
            is UnknownHostException,
            is ConnectException,
            -> AppError.Network

            is SocketTimeoutException -> AppError.Timeout

            is SQLiteException -> AppError.Storage(throwable)

            is IOException -> AppError.Storage(throwable)

            else -> AppError.Unknown(throwable)
        }
}
