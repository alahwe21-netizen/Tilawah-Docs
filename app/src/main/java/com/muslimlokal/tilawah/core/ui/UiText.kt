package com.muslimlokal.tilawah.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Teks yang ditampilkan UI. ViewModel tidak boleh memegang Context,
 * jadi pesan dikirim sebagai [UiText] dan di-resolve di composable.
 */
sealed interface UiText {
    data class Resource(
        @StringRes val id: Int,
        val args: List<Any> = emptyList(),
    ) : UiText

    data class Dynamic(
        val value: String,
    ) : UiText
}

@Suppress("SpreadOperator") // stringResource membutuhkan vararg formatArgs.
@Composable
fun UiText.asString(): String =
    when (this) {
        is UiText.Resource -> stringResource(id = id, *args.toTypedArray())
        is UiText.Dynamic -> value
    }
