package com.fikri.hafalanquran.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surah")
data class SurahEntity(
    @PrimaryKey
    val nomor: Int,
    val namaLatin: String,
    val nama: String,
    val arti: String,
    val jumlahAyat: Int,
    val tempatTurun: String
)
