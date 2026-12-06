package com.fikri.hafalanquran.ui.screen.surah

import androidx.compose.runtime.Immutable

@Immutable
data class SurahItemUi(
    val nomor: Int,
    val namaLatin: String,
    val namaArab: String,
    val arti: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val ayatTerhafal: Int,
    val progresFraksi: Float,
    val persenBulat: Int,
    val isSelesai: Boolean,
    val isBerjalan: Boolean
)

@Immutable
sealed interface DaftarSurahUiState {
    data object Loading : DaftarSurahUiState

    @Immutable
    data class Success(
        val daftarSurah: List<SurahItemUi>,
        val searchQuery: String = "",
        val isTotalEmpty: Boolean = false
    ) : DaftarSurahUiState

    @Immutable
    data class Error(val message: String) : DaftarSurahUiState
}
