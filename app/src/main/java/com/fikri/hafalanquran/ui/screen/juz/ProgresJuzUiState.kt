package com.fikri.hafalanquran.ui.screen.juz

data class JuzItemUi(
    val nomorJuz: Int,
    val progresPersen: Float,
    val ayatTerhafal: Int,
    val totalAyat: Int,
    val surahAwal: Int,
    val ayatAwal: Int,
    val surahAkhir: Int,
    val ayatAkhir: Int,
    val namaSurahAwal: String?,
    val namaSurahAkhir: String?
)

data class ProgresJuzUiState(
    val daftarJuz: List<JuzItemUi> = emptyList(),
    val selectedJuz: JuzItemUi? = null,
    val jumlahKhatam: Int = 0,
    val jumlahBerjalan: Int = 0,
    val jumlahBelumMulai: Int = 30,
    val totalJuzEkuivalen: Float = 0f
)
