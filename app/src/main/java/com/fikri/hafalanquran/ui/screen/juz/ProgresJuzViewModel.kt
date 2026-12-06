package com.fikri.hafalanquran.ui.screen.juz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.repository.SetoranRepository
import com.fikri.hafalanquran.data.repository.SurahRepository
import com.fikri.hafalanquran.domain.AyatCounts
import com.fikri.hafalanquran.domain.JuzTable
import com.fikri.hafalanquran.domain.ProgressCalculator
import com.fikri.hafalanquran.domain.model.RentangSetoran
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class ProgresJuzViewModel(
    private val surahRepository: SurahRepository,
    setoranRepository: SetoranRepository
) : ViewModel() {

    private val selectedJuzNomor = MutableStateFlow(1)

    val uiState: StateFlow<ProgresJuzUiState> = combine(
        surahRepository.observeSurah(),
        setoranRepository.observeAll(),
        selectedJuzNomor
    ) { daftarSurah, daftarSetoran, selectedNomor ->
        val surahMap = daftarSurah.associateBy { it.nomor }
        val rentangLancar = daftarSetoran
            .asSequence()
            .filter { it.status == StatusSetoran.LANCAR }
            .map { RentangSetoran(it.nomorSurah, it.ayatMulai, it.ayatSelesai) }
            .toList()

        val items = (1..JuzTable.JUMLAH_JUZ).map { nomorJuz ->
            val segmen = JuzTable.getRentangPerSurah(nomorJuz)
            val pertama = segmen.first()
            val terakhir = segmen.last()
            val totalAyat = JuzTable.totalAyatJuz(nomorJuz)
            val persen = ProgressCalculator.progresJuz(nomorJuz, rentangLancar)
            val terhafal = ((persen / 100f) * totalAyat).roundToInt()

            JuzItemUi(
                nomorJuz = nomorJuz,
                progresPersen = persen,
                ayatTerhafal = terhafal,
                totalAyat = totalAyat,
                surahAwal = pertama.nomorSurah,
                ayatAwal = pertama.ayatMulai,
                surahAkhir = terakhir.nomorSurah,
                ayatAkhir = terakhir.ayatSelesai,
                namaSurahAwal = surahMap[pertama.nomorSurah]?.namaLatin,
                namaSurahAkhir = surahMap[terakhir.nomorSurah]?.namaLatin
            )
        }

        val jumlahKhatam = items.count { it.progresPersen >= 100f }
        val jumlahBerjalan = items.count { it.progresPersen > 0f && it.progresPersen < 100f }
        val jumlahBelumMulai = items.count { it.progresPersen <= 0f }
        val totalTerhafal = ProgressCalculator.totalTerhafal(rentangLancar)
        val totalJuzEkuivalen = (totalTerhafal.toFloat() / AyatCounts.TOTAL_AYAT) * JuzTable.JUMLAH_JUZ

        ProgresJuzUiState(
            daftarJuz = items,
            selectedJuz = items.find { it.nomorJuz == selectedNomor } ?: items.firstOrNull(),
            jumlahKhatam = jumlahKhatam,
            jumlahBerjalan = jumlahBerjalan,
            jumlahBelumMulai = jumlahBelumMulai,
            totalJuzEkuivalen = totalJuzEkuivalen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ProgresJuzUiState()
    )

    init {
        viewModelScope.launch {
            surahRepository.refreshSurahIfEmpty()
        }
    }

    fun onJuzSelected(nomorJuz: Int) {
        selectedJuzNomor.value = nomorJuz
    }

    companion object {
        fun factory(
            surahRepository: SurahRepository,
            setoranRepository: SetoranRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ProgresJuzViewModel(
                    surahRepository = surahRepository,
                    setoranRepository = setoranRepository
                )
            }
        }
    }
}
