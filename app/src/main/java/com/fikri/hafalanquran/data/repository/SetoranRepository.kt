package com.fikri.hafalanquran.data.repository

import com.fikri.hafalanquran.data.local.dao.SetoranDao
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import kotlinx.coroutines.flow.Flow

class SetoranRepository(
    private val setoranDao: SetoranDao
) {
    fun observeAll(): Flow<List<SetoranEntity>> = setoranDao.getAll()

    suspend fun getById(id: Long): SetoranEntity? = setoranDao.getById(id)

    fun observeBySurah(nomorSurah: Int): Flow<List<SetoranEntity>> =
        setoranDao.getBySurah(nomorSurah)

    suspend fun getLancarBySurah(nomorSurah: Int): List<SetoranEntity> =
        setoranDao.getLancarBySurah(nomorSurah)

    suspend fun tambah(setoran: SetoranEntity): Long = setoranDao.insert(setoran)

    suspend fun ubah(setoran: SetoranEntity) = setoranDao.update(setoran)

    suspend fun hapus(setoran: SetoranEntity) = setoranDao.delete(setoran)
}
