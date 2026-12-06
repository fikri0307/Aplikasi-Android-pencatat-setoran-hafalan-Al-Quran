package com.fikri.hafalanquran.ui.screen.detailsurah

import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import com.fikri.hafalanquran.data.remote.dto.AyatDto
import com.fikri.hafalanquran.data.repository.UiResult

data class DetailSurahUiState(
    val nomorSurah: Int,
    val surah: SurahEntity? = null,
    val ayatTerhafal: Int = 0,
    val progresPersen: Float = 0f,
    val daftarSetoran: List<SetoranEntity> = emptyList(),
    val ayatLancar: Set<Int> = emptySet(),
    val ayatState: UiResult<List<AyatDto>> = UiResult.Loading
)
