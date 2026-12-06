package com.fikri.hafalanquran.ui.screen.formsetoran

import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.SurahEntity

data class FormValidationResult(
    val surahError: FieldError? = null,
    val ayatMulaiError: FieldError? = null,
    val ayatSelesaiError: FieldError? = null,
    val ayatMulaiInt: Int? = null,
    val ayatSelesaiInt: Int? = null
) {
    val isValid: Boolean
        get() = surahError == null && ayatMulaiError == null && ayatSelesaiError == null &&
            ayatMulaiInt != null && ayatSelesaiInt != null
}

object FormSetoranValidator {

    fun validate(
        selectedSurah: SurahEntity?,
        ayatMulaiText: String,
        ayatSelesaiText: String
    ): FormValidationResult {
        val mulai = ayatMulaiText.trim().toIntOrNull()
        val selesai = ayatSelesaiText.trim().toIntOrNull()

        val surahError = if (selectedSurah == null) {
            FieldError(R.string.error_surah_wajib)
        } else {
            null
        }

        val ayatMulaiError = when {
            mulai == null || mulai < 1 -> FieldError(R.string.error_ayat_mulai_minimal)
            selectedSurah != null && mulai > selectedSurah.jumlahAyat ->
                FieldError(R.string.error_ayat_mulai_melebihi_surah, selectedSurah.jumlahAyat)
            else -> null
        }

        val ayatSelesaiError = when {
            selesai == null || selesai < 1 -> FieldError(R.string.error_ayat_selesai_minimal)
            mulai != null && mulai >= 1 && selesai < mulai ->
                FieldError(R.string.error_ayat_selesai_kurang)
            selectedSurah != null && selesai > selectedSurah.jumlahAyat ->
                FieldError(R.string.error_ayat_selesai_melebihi, selectedSurah.jumlahAyat)
            else -> null
        }

        return FormValidationResult(
            surahError = surahError,
            ayatMulaiError = ayatMulaiError,
            ayatSelesaiError = ayatSelesaiError,
            ayatMulaiInt = mulai,
            ayatSelesaiInt = selesai
        )
    }
}
