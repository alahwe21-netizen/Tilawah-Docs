package com.muslimlokal.tilawah.data.local.quran.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.muslimlokal.tilawah.data.local.quran.entity.TranslationEntity

@Dao
interface TranslationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<TranslationEntity>)

    @Query("DELETE FROM translations")
    suspend fun deleteAll()

    @Query("SELECT * FROM translations WHERE surah = :surah ORDER BY ayah")
    suspend fun getBySurah(surah: Int): List<TranslationEntity>
}
