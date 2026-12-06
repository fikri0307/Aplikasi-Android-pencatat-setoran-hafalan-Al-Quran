package com.fikri.hafalanquran.data.remote

import com.fikri.hafalanquran.data.remote.dto.ApiResponse
import com.fikri.hafalanquran.data.remote.dto.DetailSurahDto
import com.fikri.hafalanquran.data.remote.dto.SurahDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {

    @GET("surat")
    suspend fun getDaftarSurah(): ApiResponse<List<SurahDto>>

    @GET("surat/{nomor}")
    suspend fun getDetailSurah(@Path("nomor") nomor: Int): ApiResponse<DetailSurahDto>
}
