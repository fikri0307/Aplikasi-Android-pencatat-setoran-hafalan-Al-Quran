package com.fikri.hafalanquran

import android.content.Context
import com.fikri.hafalanquran.data.local.database.AppDatabase
import com.fikri.hafalanquran.data.remote.ApiService
import com.fikri.hafalanquran.data.repository.SetoranRepository
import com.fikri.hafalanquran.data.repository.SurahRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Kontainer dependensi manual aplikasi HafalanQuran.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(appContext)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    val surahRepository: SurahRepository by lazy {
        SurahRepository(
            surahDao = database.surahDao(),
            apiService = apiService,
            context = appContext
        )
    }

    val setoranRepository: SetoranRepository by lazy {
        SetoranRepository(setoranDao = database.setoranDao())
    }

    private companion object {
        const val BASE_URL = "https://equran.id/api/v2/"
        const val TIMEOUT_SECONDS = 30L
    }
}
