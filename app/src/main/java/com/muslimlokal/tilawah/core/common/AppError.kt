package com.muslimlokal.tilawah.core.common

/**
 * Error domain. Pemetaan ke pesan UI ada di ARCHITECTURE bagian 7.3.
 */
sealed interface AppError {
    data object NotFound : AppError

    data object Network : AppError

    data object Timeout : AppError

    data object Unauthorized : AppError

    data object ProRequired : AppError

    data object RateLimited : AppError

    data class Storage(
        val cause: Throwable? = null,
    ) : AppError

    /** Teks Quran tidak lolos verifikasi. FATAL untuk fitur baca. */
    data class DataCorrupt(
        val detail: String,
    ) : AppError

    data class Billing(
        val responseCode: Int,
    ) : AppError

    data class Ai(
        val reason: AiFailure,
    ) : AppError

    data class Unknown(
        val cause: Throwable,
    ) : AppError
}

enum class AiFailure {
    /** JSON tidak sesuai skema. */
    InvalidResponse,

    /** AI menyebut ayat yang tidak ada. */
    UnknownAyahReference,

    /** Lolos filter output tetapi ditolak (pola fatwa/hukum). */
    ContentRejected,

    QuotaExceeded,

    Unavailable,
}
