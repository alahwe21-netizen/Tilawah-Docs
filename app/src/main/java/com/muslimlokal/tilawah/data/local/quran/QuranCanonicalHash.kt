package com.muslimlokal.tilawah.data.local.quran

import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import java.security.MessageDigest

object QuranCanonicalHash {
    fun of(rows: Iterable<AyahEntity>): String {
        val digest = MessageDigest.getInstance("SHA-256")
        rows.forEach { row ->
            val line = "${row.surah}:${row.ayah}|${row.textUthmani}\n"
            digest.update(line.toByteArray(Charsets.UTF_8))
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
