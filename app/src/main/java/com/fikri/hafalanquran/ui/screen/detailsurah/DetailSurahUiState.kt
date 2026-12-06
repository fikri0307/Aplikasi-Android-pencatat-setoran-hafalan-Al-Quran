package com.fikri.hafalanquran.ui.screen.detailsurah

import androidx.compose.runtime.Immutable
import com.fikri.hafalanquran.data.local.entity.StatusSetoran

@Immutable
data class DetailSurahInfoUi(
    val nomor: Int,
    val namaLatin: String,
    val namaArab: String,
    val arti: String,
    val jumlahAyat: Int,
    val tempatTurun: String,
    val ayatTerhafal: Int,
    val progresFraksi: Float,
    val persenBulat: Int
)

@Immutable
data class SetoranItemUi(
    val id: Long,
    val ayatMulai: Int,
    val ayatSelesai: Int,
    val tanggalFormatted: String,
    val status: StatusSetoran,
    val catatan: String
)

@Immutable
data class AyatItemUi(
    val nomorAyat: Int,
    val teksArab: String,
    val teksIndonesia: String,
    val isLancar: Boolean
)

@Immutable
sealed interface AyatUiState {
    data object Loading : AyatUiState

    @Immutable
    data class Success(val daftarAyat: List<AyatItemUi>) : AyatUiState

    @Immutable
    data class Error(val message: String) : AyatUiState
}

@Immutable
data class DetailSurahUiState(
    val nomorSurah: Int,
    val surah: DetailSurahInfoUi? = null,
    val ayatTerhafal: Int = 0,
    val daftarSetoran: List<SetoranItemUi> = emptyList(),
    val ayatState: AyatUiState = AyatUiState.Loading
)
