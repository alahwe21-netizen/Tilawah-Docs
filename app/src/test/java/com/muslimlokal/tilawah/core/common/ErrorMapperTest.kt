package com.muslimlokal.tilawah.core.common

import com.google.firebase.functions.FirebaseFunctionsException
import io.mockk.every
import io.mockk.mockk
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

    @Test
    fun `Firebase Functions unauthenticated dipetakan menjadi Unauthorized`() {
        val exception = mockk<FirebaseFunctionsException>()
        every { exception.code } returns FirebaseFunctionsException.Code.UNAUTHENTICATED

        assertEquals(AppError.Unauthorized, ErrorMapper.map(exception))
    }

    @Test
    fun `Firebase Functions permission denied dipetakan menjadi ProRequired`() {
        val exception = mockk<FirebaseFunctionsException>()
        every { exception.code } returns FirebaseFunctionsException.Code.PERMISSION_DENIED

        assertEquals(AppError.ProRequired, ErrorMapper.map(exception))
    }

    @Test
    fun `Firebase Functions resource exhausted dipetakan menjadi RateLimited`() {
        val exception = mockk<FirebaseFunctionsException>()
        every { exception.code } returns FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED

        assertEquals(AppError.RateLimited, ErrorMapper.map(exception))
    }

    @Test
    fun `Firebase Functions deadline exceeded dipetakan menjadi Timeout`() {
        val exception = mockk<FirebaseFunctionsException>()
        every { exception.code } returns FirebaseFunctionsException.Code.DEADLINE_EXCEEDED

        assertEquals(AppError.Timeout, ErrorMapper.map(exception))
    }

    @Test
    fun `Firebase Functions code lain dipetakan menjadi Unknown`() {
        val exception = mockk<FirebaseFunctionsException>()
        every { exception.code } returns FirebaseFunctionsException.Code.INTERNAL

        assertEquals(AppError.Unknown(exception), ErrorMapper.map(exception))
    }
}
