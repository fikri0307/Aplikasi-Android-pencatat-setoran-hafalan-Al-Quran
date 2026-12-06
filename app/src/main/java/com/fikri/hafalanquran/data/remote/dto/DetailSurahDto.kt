package com.fikri.hafalanquran.data.remote.dto

import com.google.gson.annotations.SerializedName

data class DetailSurahDto(
    @SerializedName("nomor")
    val nomor: Int,
    @SerializedName("nama")
    val nama: String,
    @SerializedName("namaLatin")
    val namaLatin: String,
    @SerializedName("jumlahAyat")
    val jumlahAyat: Int,
    @SerializedName("tempatTurun")
    val tempatTurun: String,
    @SerializedName("arti")
    val arti: String,
    @SerializedName("ayat")
    val ayat: List<AyatDto>
)

data class AyatDto(
    @SerializedName("nomorAyat")
    val nomorAyat: Int,
    @SerializedName("teksArab")
    val teksArab: String,
    @SerializedName("teksLatin")
    val teksLatin: String,
    @SerializedName("teksIndonesia")
    val teksIndonesia: String
)
