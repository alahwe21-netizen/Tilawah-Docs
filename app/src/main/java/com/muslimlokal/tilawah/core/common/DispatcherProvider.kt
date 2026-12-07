package com.muslimlokal.tilawah.core.common

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject

/**
 * Abstraksi dispatcher agar kode produksi tidak meng-hardcode [Dispatchers.IO].
 */
interface DispatcherProvider {
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
    val main: CoroutineDispatcher
}

class DefaultDispatcherProvider
    @Inject
    constructor() : DispatcherProvider {
        override val io: CoroutineDispatcher = Dispatchers.IO

        override val default: CoroutineDispatcher = Dispatchers.Default

        override val main: CoroutineDispatcher = Dispatchers.Main.immediate
    }
