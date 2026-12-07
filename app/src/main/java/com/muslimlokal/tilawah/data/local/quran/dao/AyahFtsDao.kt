package com.muslimlokal.tilawah.data.local.quran.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.muslimlokal.tilawah.data.local.quran.entity.AyahFtsEntity

@Dao
interface AyahFtsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rows: List<AyahFtsEntity>)

    @Query("DELETE FROM ayahs_fts")
    suspend fun deleteAll()

    @Query("SELECT surah, ayah, textSimpleClean, textTranslation FROM ayahs_fts WHERE ayahs_fts MATCH :query ORDER BY surah, ayah")
    suspend fun search(query: String): List<AyahFtsEntity>
}
