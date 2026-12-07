package com.muslimlokal.tilawah.core.common

import kotlinx.coroutines.CancellationException

/**
 * Menjalankan [block] dan mengubah exception menjadi [AppResult.Failure].
 *
 * [CancellationException] selalu dilempar ulang agar pembatalan coroutine tidak tertelan.
 */
@Suppress("TooGenericExceptionCaught") // Menangkap Throwable adalah kontrak fungsi ini.
inline fun <T> runCatchingApp(block: () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (throwable: Throwable) {
        AppResult.Failure(ErrorMapper.map(throwable))
    }
