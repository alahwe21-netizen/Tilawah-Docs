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

    @Query("SELECT * FROM ayahs ORDER BY surah, ayah")
    suspend fun getAllOrderedForHash(): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surah = :surah AND ayah = :ayah LIMIT 1")
    suspend fun find(
        surah: Int,
        ayah: Int,
    ): AyahEntity?
}
