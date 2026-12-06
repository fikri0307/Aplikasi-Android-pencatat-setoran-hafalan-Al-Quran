package com.fikri.hafalanquran.ui.screen.surah

import com.fikri.hafalanquran.data.local.entity.SurahEntity

data class SurahItemUi(
    val surah: SurahEntity,
    val ayatTerhafal: Int,
    val progresPersen: Float
)

sealed interface DaftarSurahUiState {
    data object Loading : DaftarSurahUiState

    data class Success(
        val daftarSurah: List<SurahItemUi>,
        val searchQuery: String = "",
        val isTotalEmpty: Boolean = false
    ) : DaftarSurahUiState

    data class Error(val message: String) : DaftarSurahUiState
}
