package com.fikri.hafalanquran.ui.screen.beranda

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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BerandaViewModel(
    private val surahRepository: SurahRepository,
    setoranRepository: SetoranRepository
) : ViewModel() {

    val uiState: StateFlow<BerandaUiState> = combine(
        surahRepository.observeSurah(),
        setoranRepository.observeAll()
    ) { daftarSurah, daftarSetoran ->
        val surahMap = daftarSurah.associateBy { it.nomor }
        val rentangLancar = daftarSetoran
            .asSequence()
            .filter { it.status == StatusSetoran.LANCAR }
            .map { RentangSetoran(it.nomorSurah, it.ayatMulai, it.ayatSelesai) }
            .toList()

        val totalTerhafal = ProgressCalculator.totalTerhafal(rentangLancar)
        val totalPersen = (totalTerhafal.toFloat() / AyatCounts.TOTAL_AYAT) * 100f
        val surahKhatam = (1..AyatCounts.JUMLAH_SURAH).count { nomor ->
            ProgressCalculator.progresSurah(nomor, rentangLancar) >= 100f
        }
        val juzTersentuh = (1..JuzTable.JUMLAH_JUZ).count { nomorJuz ->
            ProgressCalculator.progresJuz(nomorJuz, rentangLancar) > 0f
        }

        val setoranTerakhir = daftarSetoran.firstOrNull()?.let { entity ->
            SetoranRingkasUi(
                setoran = entity,
                namaSurah = surahMap[entity.nomorSurah]?.namaLatin
            )
        }

        val perluDiulang = daftarSetoran
            .asSequence()
            .filter { it.status == StatusSetoran.PERLU_DIULANG }
            .take(MAX_PERLU_DIULANG)
            .map { entity ->
                SetoranRingkasUi(
                    setoran = entity,
                    namaSurah = surahMap[entity.nomorSurah]?.namaLatin
                )
            }
            .toList()

        BerandaUiState(
            totalAyatTerhafal = totalTerhafal,
            totalAyatQuran = AyatCounts.TOTAL_AYAT,
            totalProgresPersen = totalPersen,
            surahKhatamCount = surahKhatam,
            juzTersentuhCount = juzTersentuh,
            setoranTerakhir = setoranTerakhir,
            daftarPerluDiulang = perluDiulang,
            isKosong = daftarSetoran.isEmpty()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = BerandaUiState()
    )

    init {
        viewModelScope.launch {
            surahRepository.refreshSurahIfEmpty()
        }
    }

    companion object {
        private const val MAX_PERLU_DIULANG = 3

        fun factory(
            surahRepository: SurahRepository,
            setoranRepository: SetoranRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BerandaViewModel(
                    surahRepository = surahRepository,
                    setoranRepository = setoranRepository
                )
            }
        }
    }
}
