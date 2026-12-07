package com.muslimlokal.tilawah.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ErrorMapperTest {
    @Test
    fun `UnknownHostException dipetakan menjadi Network`() {
        assertEquals(AppError.Network, ErrorMapper.map(UnknownHostException("dns")))
    }

    @Test
    fun `ConnectException dipetakan menjadi Network`() {
        assertEquals(AppError.Network, ErrorMapper.map(ConnectException("ditolak")))
    }

    @Test
    fun `SocketTimeoutException dipetakan menjadi Timeout`() {
        assertEquals(AppError.Timeout, ErrorMapper.map(SocketTimeoutException("timeout")))
    }

    @Test
    fun `IOException dipetakan menjadi Storage dengan cause`() {
        val cause = IOException("io")

        val mapped = ErrorMapper.map(cause)

        assertTrue(mapped is AppError.Storage)
        assertEquals(cause, (mapped as AppError.Storage).cause)
    }

    @Test
    fun `exception tak dikenal dipetakan menjadi Unknown`() {
        val cause = IllegalStateException("tak terduga")

        assertEquals(AppError.Unknown(cause), ErrorMapper.map(cause))
    }
}
