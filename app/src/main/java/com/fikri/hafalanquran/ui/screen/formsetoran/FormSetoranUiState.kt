package com.fikri.hafalanquran.ui.screen.formsetoran

import androidx.annotation.StringRes
import com.fikri.hafalanquran.data.local.entity.StatusSetoran
import com.fikri.hafalanquran.data.local.entity.SurahEntity

data class FieldError(
    @param:StringRes val resId: Int,
    val arg: Int? = null
)

data class FormSetoranUiState(
    val isEditMode: Boolean = false,
    val daftarSurah: List<SurahEntity> = emptyList(),
    val selectedSurah: SurahEntity? = null,
    val ayatMulai: String = "",
    val ayatSelesai: String = "",
    val tanggalMillis: Long = System.currentTimeMillis(),
    val status: StatusSetoran = StatusSetoran.LANCAR,
    val catatan: String = "",
    val surahError: FieldError? = null,
    val ayatMulaiError: FieldError? = null,
    val ayatSelesaiError: FieldError? = null,
    val isLoadingSurah: Boolean = true,
    val surahLoadError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false
)
