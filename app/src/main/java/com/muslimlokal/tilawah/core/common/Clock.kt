package com.muslimlokal.tilawah.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Abstraksi waktu agar logika streak dan target harian dapat diuji dengan [FakeClock].
 */
interface Clock {
    fun now(): Instant

    fun today(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate
}

class DefaultClock
    @Inject
    constructor() : Clock {
        override fun now(): Instant = Instant.now()

        override fun today(zoneId: ZoneId): LocalDate = LocalDate.now(zoneId)
    }
