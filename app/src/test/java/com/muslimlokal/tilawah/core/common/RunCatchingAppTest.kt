package com.muslimlokal.tilawah.core.common

import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class RunCatchingAppTest {
    @Test
    fun `saat blok berhasil, hasilnya Success berisi nilai`() {
        // Given
        val value = 42

        // When
        val result = runCatchingApp { value }

        // Then
        assertEquals(AppResult.Success(value), result)
    }

    @Test
    fun `saat blok melempar IOException, hasilnya Failure Storage`() {
        // Given
        val failure = IOException("disk penuh")

        // When
        val result = runCatchingApp<Unit> { throw failure }

        // Then
        assertTrue(result is AppResult.Failure)
        assertEquals(AppError.Storage(failure), (result as AppResult.Failure).error)
    }

    @Test
    fun `saat blok melempar SocketTimeoutException, hasilnya Failure Timeout`() {
        // When
        val result = runCatchingApp<Unit> { throw SocketTimeoutException("lambat") }

        // Then
        assertEquals(AppResult.Failure(AppError.Timeout), result)
    }

    @Test
    fun `saat blok melempar CancellationException, exception dilempar ulang apa adanya`() {
        // Given
        val cancellation = CancellationException("dibatalkan")

        // When
        val thrown =
            assertThrows(CancellationException::class.java) {
                runCatchingApp<Unit> { throw cancellation }
            }

        // Then
        assertSame(cancellation, thrown)
    }
}
