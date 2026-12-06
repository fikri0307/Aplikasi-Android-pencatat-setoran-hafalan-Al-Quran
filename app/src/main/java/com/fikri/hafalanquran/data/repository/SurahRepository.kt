package com.fikri.hafalanquran.data.repository

import android.content.Context
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.dao.SurahDao
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import com.fikri.hafalanquran.data.remote.ApiService
import com.fikri.hafalanquran.data.remote.dto.AyatDto
import com.fikri.hafalanquran.data.remote.dto.toEntities
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

class SurahRepository(
    private val surahDao: SurahDao,
    private val apiService: ApiService,
    context: Context
) {
    private val appContext = context.applicationContext

    fun observeSurah(): Flow<List<SurahEntity>> = surahDao.getAll()

    fun observeSurahByNomor(nomor: Int): Flow<SurahEntity?> = surahDao.observeByNomor(nomor)

    suspend fun refreshSurahIfEmpty(): UiResult<Unit> {
        if (surahDao.count() > 0) {
            return UiResult.Success(Unit)
        }
        return forceRefresh()
    }

    suspend fun forceRefresh(): UiResult<Unit> = safeApiCall {
        val response = apiService.getDaftarSurah()
        if (response.code != HTTP_OK) {
            return@safeApiCall UiResult.Error(
                response.message.ifBlank { appContext.getString(R.string.error_server) }
            )
        }
        surahDao.insertAll(response.data.toEntities())
        UiResult.Success(Unit)
    }

    suspend fun getDetailSurah(nomor: Int): UiResult<List<AyatDto>> = safeApiCall {
        val response = apiService.getDetailSurah(nomor)
        if (response.code != HTTP_OK) {
            return@safeApiCall UiResult.Error(
                response.message.ifBlank { appContext.getString(R.string.error_server) }
            )
        }
        UiResult.Success(response.data.ayat)
    }

    private suspend inline fun <T> safeApiCall(
        block: () -> UiResult<T>
    ): UiResult<T> {
        return try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            UiResult.Error(appContext.getString(R.string.error_network))
        } catch (e: HttpException) {
            UiResult.Error(appContext.getString(R.string.error_http, e.code()))
        } catch (_: Exception) {
            UiResult.Error(appContext.getString(R.string.error_unknown))
        }
    }

    private companion object {
        const val HTTP_OK = 200
    }
}
