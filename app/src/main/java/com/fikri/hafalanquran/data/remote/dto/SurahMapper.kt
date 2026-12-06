package com.fikri.hafalanquran.data.remote.dto

import com.fikri.hafalanquran.data.local.entity.SurahEntity

fun SurahDto.toEntity(): SurahEntity = SurahEntity(
    nomor = nomor,
    namaLatin = namaLatin,
    nama = nama,
    arti = arti,
    jumlahAyat = jumlahAyat,
    tempatTurun = tempatTurun
)

fun List<SurahDto>.toEntities(): List<SurahEntity> = map { it.toEntity() }
