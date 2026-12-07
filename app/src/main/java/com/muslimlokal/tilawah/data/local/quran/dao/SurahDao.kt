package com.muslimlokal.tilawah.data.local.quran.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.muslimlokal.tilawah.data.local.quran.entity.SurahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<SurahEntity>)

    @Query("DELETE FROM surahs")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun count(): Int

    @Query("SELECT * FROM surahs ORDER BY id")
    fun observeAll(): Flow<List<SurahEntity>>
}
