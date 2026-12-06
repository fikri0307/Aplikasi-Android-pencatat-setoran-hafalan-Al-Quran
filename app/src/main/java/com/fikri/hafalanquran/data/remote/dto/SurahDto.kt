package com.fikri.hafalanquran.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SurahDto(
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
    val arti: String
)
