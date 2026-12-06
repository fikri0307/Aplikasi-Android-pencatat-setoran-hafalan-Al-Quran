package com.fikri.hafalanquran.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.SurahEntity

data class SurahWithSetoran(
    @Embedded
    val surah: SurahEntity,
    @Relation(
        parentColumn = "nomor",
        entityColumn = "nomorSurah"
    )
    val daftarSetoran: List<SetoranEntity>
)
