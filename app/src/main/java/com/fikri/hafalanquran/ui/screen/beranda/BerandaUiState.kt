package com.fikri.hafalanquran.ui.screen.beranda

import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.domain.AyatCounts

data class SetoranRingkasUi(
    val setoran: SetoranEntity,
    val namaSurah: String?
)

data class BerandaUiState(
    val totalAyatTerhafal: Int = 0,
    val totalAyatQuran: Int = AyatCounts.TOTAL_AYAT,
    val totalProgresPersen: Float = 0f,
    val surahKhatamCount: Int = 0,
    val juzTersentuhCount: Int = 0,
    val setoranTerakhir: SetoranRingkasUi? = null,
    val daftarPerluDiulang: List<SetoranRingkasUi> = emptyList(),
    val isKosong: Boolean = true
)
