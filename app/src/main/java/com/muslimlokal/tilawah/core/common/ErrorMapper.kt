package com.muslimlokal.tilawah.core.common

import android.database.sqlite.SQLiteException
import com.google.firebase.functions.FirebaseFunctionsException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Memetakan exception teknis ke [AppError] domain.
 *
 * Firebase Functions dipetakan ke error domain agar lapisan UI tidak bergantung pada SDK Firebase.
 */
object ErrorMapper {
    fun map(throwable: Throwable): AppError =
        when (throwable) {
            is UnknownHostException,
            is ConnectException,
            -> {
                AppError.Network
            }

            is SocketTimeoutException -> {
                AppError.Timeout
            }

            is SQLiteException -> {
                AppError.Storage(throwable)
            }

            is IOException -> {
                AppError.Storage(throwable)
            }

            is FirebaseFunctionsException -> {
                when (throwable.code) {
                    FirebaseFunctionsException.Code.UNAUTHENTICATED -> AppError.Unauthorized
                    FirebaseFunctionsException.Code.PERMISSION_DENIED -> AppError.ProRequired
                    FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED -> AppError.RateLimited
                    FirebaseFunctionsException.Code.DEADLINE_EXCEEDED -> AppError.Timeout
                    else -> AppError.Unknown(throwable)
                }
            }

            else -> {
                AppError.Unknown(throwable)
            }
        }
}
