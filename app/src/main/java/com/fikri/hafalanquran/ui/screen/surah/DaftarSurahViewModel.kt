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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(FlowPreview::class)
class DaftarSurahViewModel(
    private val surahRepository: SurahRepository,
    setoranRepository: SetoranRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val refreshStatus = MutableStateFlow<UiResult<Unit>>(UiResult.Loading)

    private val debouncedKeywordFlow = _searchQuery
        .map { it.trim() }
        .debounce { keyword -> if (keyword.isEmpty()) 0L else SEARCH_DEBOUNCE_MS }
        .distinctUntilChanged()

    private val surahWithProgressFlow = combine(
        surahRepository.observeSurah(),
        setoranRepository.observeAll()
    ) { daftarSurah, daftarSetoran ->
        val rentangLancarBySurah = daftarSetoran
            .asSequence()
            .filter { it.status == StatusSetoran.LANCAR }
            .map { RentangSetoran(it.nomorSurah, it.ayatMulai, it.ayatSelesai) }
            .groupBy { it.nomorSurah }

        daftarSurah.map { surah ->
            val setoranSurah = rentangLancarBySurah[surah.nomor].orEmpty()
            val persen = ProgressCalculator.progresSurah(surah.nomor, setoranSurah)
            val terhafal = ((persen / 100f) * surah.jumlahAyat).roundToInt()
            val persenBulat = persen.roundToInt()
            SurahItemUi(
                nomor = surah.nomor,
                namaLatin = surah.namaLatin,
                namaArab = surah.nama,
                arti = surah.arti,
                jumlahAyat = surah.jumlahAyat,
                tempatTurun = surah.tempatTurun,
                ayatTerhafal = terhafal,
                progresFraksi = (persen / 100f).coerceIn(0f, 1f),
                persenBulat = persenBulat,
                isSelesai = persen >= 100f,
                isBerjalan = persen > 0f && persen < 100f
            )
        }
    }

    val uiState: StateFlow<DaftarSurahUiState> = combine(
        surahWithProgressFlow,
        debouncedKeywordFlow,
        refreshStatus
    ) { allItems, keyword, status ->
        if (allItems.isEmpty()) {
            return@combine when (status) {
                is UiResult.Error -> DaftarSurahUiState.Error(status.message)
                is UiResult.Loading -> DaftarSurahUiState.Loading
                is UiResult.Success -> DaftarSurahUiState.Success(
                    daftarSurah = emptyList(),
                    isTotalEmpty = true
                )
            }
        }

        val filtered = if (keyword.isEmpty()) {
            allItems
        } else {
            val nomorQuery = keyword.toIntOrNull()
            allItems.filter { item ->
                item.namaLatin.contains(keyword, ignoreCase = true) ||
                    (nomorQuery != null && item.nomor == nomorQuery) ||
                    item.nomor.toString().contains(keyword)
            }
        }

        DaftarSurahUiState.Success(
            daftarSurah = filtered,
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
        _searchQuery.value = query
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
        private const val SEARCH_DEBOUNCE_MS = 300L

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
