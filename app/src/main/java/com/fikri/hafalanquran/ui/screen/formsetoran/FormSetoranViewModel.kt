package com.fikri.hafalanquran.ui.screen.formsetoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import com.fikri.hafalanquran.data.repository.SetoranRepository
import com.fikri.hafalanquran.data.repository.SurahRepository
import com.fikri.hafalanquran.data.repository.UiResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormSetoranViewModel(
    private val surahRepository: SurahRepository,
    private val setoranRepository: SetoranRepository,
    nomorSurahAwal: Int? = null,
    private val setoranId: Long? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormSetoranUiState())
    val uiState: StateFlow<FormSetoranUiState> = _uiState.asStateFlow()

    private var pendingSurahNomor: Int? = nomorSurahAwal

    init {
        observeDaftarSurah()
        muatDaftarSurah()
        if (setoranId != null && setoranId > 0L) {
            muatSetoranUntukEdit(setoranId)
        }
    }

    fun onRetryLoadSurah() {
        muatDaftarSurah()
    }

    private fun muatDaftarSurah() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSurah = true, surahLoadError = null) }
            when (val result = surahRepository.refreshSurahIfEmpty()) {
                is UiResult.Error -> {
                    _uiState.update { it.copy(isLoadingSurah = false, surahLoadError = result.message) }
                }
                else -> {
                    _uiState.update { it.copy(isLoadingSurah = false, surahLoadError = null) }
                }
            }
        }
    }

    private fun observeDaftarSurah() {
        viewModelScope.launch {
            surahRepository.observeSurah().collect { daftar ->
                _uiState.update { state ->
                    val resolvedSurah = state.selectedSurah
                        ?: pendingSurahNomor?.let { nomor -> daftar.find { it.nomor == nomor } }
                    state.copy(
                        daftarSurah = daftar,
                        selectedSurah = resolvedSurah,
                        isLoadingSurah = if (daftar.isNotEmpty()) false else state.isLoadingSurah,
                        surahLoadError = if (daftar.isNotEmpty()) null else state.surahLoadError
                    )
                }
            }
        }
    }

    private fun muatSetoranUntukEdit(id: Long) {
        viewModelScope.launch {
            val existing = setoranRepository.getById(id) ?: return@launch
            pendingSurahNomor = existing.nomorSurah
            _uiState.update { state ->
                val resolvedSurah = state.daftarSurah.find { it.nomor == existing.nomorSurah }
                    ?: state.selectedSurah
                state.copy(
                    isEditMode = true,
                    selectedSurah = resolvedSurah,
                    ayatMulai = existing.ayatMulai.toString(),
                    ayatSelesai = existing.ayatSelesai.toString(),
                    tanggalMillis = existing.tanggal,
                    status = existing.status,
                    catatan = existing.catatan
                )
            }
        }
    }

    fun onSurahSelected(surah: SurahEntity) {
        pendingSurahNomor = surah.nomor
        _uiState.update {
            it.copy(
                selectedSurah = surah,
                surahError = null,
                ayatMulaiError = null,
                ayatSelesaiError = null
            )
        }
    }

    fun onAyatMulaiChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(ayatMulai = digitsOnly, ayatMulaiError = null) }
    }

    fun onAyatSelesaiChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }
        _uiState.update { it.copy(ayatSelesai = digitsOnly, ayatSelesaiError = null) }
    }

    fun onTanggalSelected(tanggalMillis: Long) {
        _uiState.update { it.copy(tanggalMillis = tanggalMillis) }
    }

    fun onStatusSelected(status: StatusSetoran) {
        _uiState.update { it.copy(status = status) }
    }

    fun onCatatanChange(catatan: String) {
        _uiState.update { it.copy(catatan = catatan) }
    }

    fun onSimpan() {
        val state = _uiState.value
        if (state.isSaving) return

        val validation = FormSetoranValidator.validate(
            selectedSurah = state.selectedSurah,
            ayatMulaiText = state.ayatMulai,
            ayatSelesaiText = state.ayatSelesai
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    surahError = validation.surahError,
                    ayatMulaiError = validation.ayatMulaiError,
                    ayatSelesaiError = validation.ayatSelesaiError
                )
            }
            return
        }

        val validSurah = state.selectedSurah ?: return
        val validMulai = validation.ayatMulaiInt ?: return
        val validSelesai = validation.ayatSelesaiInt ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val entity = SetoranEntity(
                id = if (state.isEditMode && setoranId != null) setoranId else 0L,
                nomorSurah = validSurah.nomor,
                ayatMulai = validMulai,
                ayatSelesai = validSelesai,
                tanggal = state.tanggalMillis,
                status = state.status,
                catatan = state.catatan.trim()
            )
            if (state.isEditMode) {
                setoranRepository.ubah(entity)
            } else {
                setoranRepository.tambah(entity)
            }
            _uiState.update { it.copy(isSaving = false, isSaved = true) }
        }
    }

    companion object {
        fun factory(
            surahRepository: SurahRepository,
            setoranRepository: SetoranRepository,
            nomorSurahAwal: Int?,
            setoranId: Long?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                FormSetoranViewModel(
                    surahRepository = surahRepository,
                    setoranRepository = setoranRepository,
                    nomorSurahAwal = nomorSurahAwal,
                    setoranId = setoranId
                )
            }
        }
    }
}
