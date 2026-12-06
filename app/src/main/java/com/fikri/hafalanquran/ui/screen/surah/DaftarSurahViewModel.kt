package com.fikri.hafalanquran.ui.screen.surah

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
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

class DaftarSurahViewModel(
    private val surahRepository: SurahRepository,
    setoranRepository: SetoranRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val refreshStatus = MutableStateFlow<UiResult<Unit>>(UiResult.Loading)

    val uiState: StateFlow<DaftarSurahUiState> = combine(
        surahRepository.observeSurah(),
        setoranRepository.observeAll(),
        searchQuery,
        refreshStatus
    ) { daftarSurah, daftarSetoran, query, status ->
        if (daftarSurah.isEmpty()) {
            return@combine when (status) {
                is UiResult.Error -> DaftarSurahUiState.Error(status.message)
                is UiResult.Loading -> DaftarSurahUiState.Loading
                is UiResult.Success -> DaftarSurahUiState.Success(
                    daftarSurah = emptyList(),
                    searchQuery = query,
                    isTotalEmpty = true
                )
            }
        }

        val rentangLancarBySurah = daftarSetoran
            .asSequence()
            .filter { it.status == StatusSetoran.LANCAR }
            .map { RentangSetoran(it.nomorSurah, it.ayatMulai, it.ayatSelesai) }
            .groupBy { it.nomorSurah }

        val keyword = query.trim()
        val filtered = if (keyword.isEmpty()) {
            daftarSurah
        } else {
            val nomorQuery = keyword.toIntOrNull()
            daftarSurah.filter { surah ->
                surah.namaLatin.contains(keyword, ignoreCase = true) ||
                    (nomorQuery != null && surah.nomor == nomorQuery) ||
                    surah.nomor.toString().contains(keyword)
            }
        }

        val items = filtered.map { surah ->
            val setoranSurah = rentangLancarBySurah[surah.nomor].orEmpty()
            val persen = ProgressCalculator.progresSurah(surah.nomor, setoranSurah)
            val terhafal = ((persen / 100f) * surah.jumlahAyat).roundToInt()
            SurahItemUi(
                surah = surah,
                ayatTerhafal = terhafal,
                progresPersen = persen
            )
        }

        DaftarSurahUiState.Success(
            daftarSurah = items,
            searchQuery = query,
            isTotalEmpty = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DaftarSurahUiState.Loading
    )

    init {
        muatAwal()
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onRetry() {
        viewModelScope.launch {
            refreshStatus.value = UiResult.Loading
            refreshStatus.value = surahRepository.forceRefresh()
        }
    }

    private fun muatAwal() {
        viewModelScope.launch {
            refreshStatus.value = UiResult.Loading
            refreshStatus.value = surahRepository.refreshSurahIfEmpty()
        }
    }

    companion object {
        fun factory(
            surahRepository: SurahRepository,
            setoranRepository: SetoranRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DaftarSurahViewModel(
                    surahRepository = surahRepository,
                    setoranRepository = setoranRepository
                )
            }
        }
    }
}
