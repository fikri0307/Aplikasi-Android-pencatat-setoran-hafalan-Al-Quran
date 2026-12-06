package com.fikri.hafalanquran.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SetoranDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setoran: SetoranEntity): Long

    @Update
    suspend fun update(setoran: SetoranEntity)

    @Delete
    suspend fun delete(setoran: SetoranEntity)

    @Query("SELECT * FROM setoran WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): SetoranEntity?

    @Query("SELECT * FROM setoran ORDER BY tanggal DESC, id DESC")
    fun getAll(): Flow<List<SetoranEntity>>

    @Query("SELECT * FROM setoran WHERE nomorSurah = :nomorSurah ORDER BY tanggal DESC, id DESC")
    fun getBySurah(nomorSurah: Int): Flow<List<SetoranEntity>>

    @Query(
        "SELECT * FROM setoran " +
            "WHERE nomorSurah = :nomorSurah AND status = 'LANCAR' " +
            "ORDER BY ayatMulai ASC, ayatSelesai ASC"
    )
    suspend fun getLancarBySurah(nomorSurah: Int): List<SetoranEntity>
}
