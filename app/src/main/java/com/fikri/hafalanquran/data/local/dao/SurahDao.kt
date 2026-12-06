package com.fikri.hafalanquran.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(surahList: List<SurahEntity>)

    @Query("SELECT * FROM surah ORDER BY nomor ASC")
    fun getAll(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surah WHERE nomor = :nomor LIMIT 1")
    suspend fun getByNomor(nomor: Int): SurahEntity?

    @Query("SELECT * FROM surah WHERE nomor = :nomor LIMIT 1")
    fun observeByNomor(nomor: Int): Flow<SurahEntity?>

    @Query("SELECT COUNT(*) FROM surah")
    suspend fun count(): Int
}
