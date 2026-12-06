package com.fikri.hafalanquran.ui.screen.detailsurah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.remote.dto.AyatDto
import com.fikri.hafalanquran.data.repository.SetoranRepository
import com.fikri.hafalanquran.data.repository.SurahRepository
import com.fikri.hafalanquran.data.repository.UiResult
import com.fikri.hafalanquran.domain.ProgressCalculator
import com.fikri.hafalanquran.domain.model.RentangSetoran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class DetailSurahViewModel(
    private val nomorSurah: Int,
    private val surahRepository: SurahRepository,
    private val setoranRepository: SetoranRepository
) : ViewModel() {

    private val ayatResult = MutableStateFlow<UiResult<List<AyatDto>>>(UiResult.Loading)

    val uiState: StateFlow<DetailSurahUiState> = combine(
        surahRepository.observeSurahByNomor(nomorSurah),
        setoranRepository.observeBySurah(nomorSurah),
        ayatResult
    ) { surah, daftarSetoran, ayatState ->
        val setoranLancar = daftarSetoran.filter { it.status == StatusSetoran.LANCAR }
        val rentangLancar = setoranLancar.map {
            RentangSetoran(it.nomorSurah, it.ayatMulai, it.ayatSelesai)
        }
        val progresPersen = ProgressCalculator.progresSurah(nomorSurah, rentangLancar)
        val ayatLancarSet = buildSet {
            for (item in setoranLancar) {
                for (ayat in item.ayatMulai..item.ayatSelesai) {
                    add(ayat)
                }
            }
        }
        val jumlahAyat = surah?.jumlahAyat ?: 0
        val ayatTerhafal = if (jumlahAyat > 0) {
            ((progresPersen / 100f) * jumlahAyat).roundToInt()
        } else {
            ayatLancarSet.size
        }

        DetailSurahUiState(
            nomorSurah = nomorSurah,
            surah = surah,
            ayatTerhafal = ayatTerhafal,
            progresPersen = progresPersen,
            daftarSetoran = daftarSetoran,
            ayatLancar = ayatLancarSet,
            ayatState = ayatState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DetailSurahUiState(nomorSurah = nomorSurah)
    )

    init {
        viewModelScope.launch {
            surahRepository.refreshSurahIfEmpty()
        }
        muatAyat()
    }

    fun onRetryAyat() {
        muatAyat()
    }

    fun onHapusSetoran(setoran: SetoranEntity) {
        viewModelScope.launch {
            setoranRepository.hapus(setoran)
        }
    }

    private fun muatAyat() {
        viewModelScope.launch {
            ayatResult.value = UiResult.Loading
            ayatResult.value = surahRepository.getDetailSurah(nomorSurah)
        }
    }

    companion object {
        fun factory(
            nomorSurah: Int,
            surahRepository: SurahRepository,
            setoranRepository: SetoranRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DetailSurahViewModel(
                    nomorSurah = nomorSurah,
                    surahRepository = surahRepository,
                    setoranRepository = setoranRepository
                )
            }
        }
    }
}
