package com.muslimlokal.tilawah.data.local.quran.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AyahDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<AyahEntity>)

    @Query("DELETE FROM ayahs")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun count(): Int

    @Query("SELECT * FROM ayahs WHERE surah = :surah ORDER BY ayah")
    fun observeBySurah(surah: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE surah = :surah ORDER BY ayah")
    suspend fun getBySurah(surah: Int): List<AyahEntity>

    @Query("SELECT DISTINCT juz FROM ayahs WHERE juz BETWEEN 1 AND 30 ORDER BY juz")
    fun observeJuzList(): Flow<List<Int>>

    @Query("SELECT * FROM ayahs WHERE juz = :juz ORDER BY surah, ayah")
    fun observeByJuz(juz: Int): Flow<List<AyahEntity>>

    @Query("SELECT COUNT(*) FROM ayahs WHERE juz IS NULL OR juz = 0 OR juz < 1 OR juz > 30")
    suspend fun countInvalidJuz(): Int

    @Query("SELECT COUNT(*) FROM ayahs WHERE halaman IS NULL OR halaman = 0 OR halaman < 1 OR halaman > 604")
    suspend fun countInvalidHalaman(): Int

    @Query("SELECT COUNT(DISTINCT juz) FROM ayahs WHERE juz BETWEEN 1 AND 30")
    suspend fun countJuz(): Int

    @Query("SELECT * FROM ayahs ORDER BY surah, ayah")
    suspend fun getAllOrderedForHash(): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surah = :surah AND ayah = :ayah LIMIT 1")
    suspend fun find(
        surah: Int,
        ayah: Int,
    ): AyahEntity?
}
