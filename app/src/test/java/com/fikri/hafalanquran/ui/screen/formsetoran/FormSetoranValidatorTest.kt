package com.fikri.hafalanquran.ui.screen.formsetoran

import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.data.local.entity.SurahEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormSetoranValidatorTest {

    private val alBaqarah = SurahEntity(
        nomor = 2,
        namaLatin = "Al-Baqarah",
        nama = "البقرة",
        arti = "Sapi Betina",
        jumlahAyat = 286,
        tempatTurun = "Madaniyah"
    )

    @Test
    fun inputValidMenghasilkanIsValidTrue() {
        val result = FormSetoranValidator.validate(
            selectedSurah = alBaqarah,
            ayatMulaiText = "1",
            ayatSelesaiText = "286"
        )

        assertTrue(result.isValid)
        assertNull(result.surahError)
        assertNull(result.ayatMulaiError)
        assertNull(result.ayatSelesaiError)
        assertEquals(1, result.ayatMulaiInt)
        assertEquals(286, result.ayatSelesaiInt)
    }

    @Test
    fun surahBelumDipilihMemunculkanErrorSurahWajib() {
        val result = FormSetoranValidator.validate(
            selectedSurah = null,
            ayatMulaiText = "1",
            ayatSelesaiText = "5"
        )

        assertFalse(result.isValid)
        assertEquals(R.string.error_surah_wajib, result.surahError?.resId)
    }

    @Test
    fun ayatSelesaiMelebihiJumlahAyatMemunculkanErrorDenganArgumenJumlahAyat() {
        val result = FormSetoranValidator.validate(
            selectedSurah = alBaqarah,
            ayatMulaiText = "1",
            ayatSelesaiText = "290"
        )

        assertFalse(result.isValid)
        assertEquals(R.string.error_ayat_selesai_melebihi, result.ayatSelesaiError?.resId)
        assertEquals(286, result.ayatSelesaiError?.arg)
    }

    @Test
    fun ayatMulaiLebihBesarDariAyatSelesaiMemunculkanError() {
        val result = FormSetoranValidator.validate(
            selectedSurah = alBaqarah,
            ayatMulaiText = "10",
            ayatSelesaiText = "5"
        )

        assertFalse(result.isValid)
        assertEquals(R.string.error_ayat_selesai_kurang, result.ayatSelesaiError?.resId)
    }

    @Test
    fun ayatMulaiKurangDariSatuMemunculkanError() {
        val result = FormSetoranValidator.validate(
            selectedSurah = alBaqarah,
            ayatMulaiText = "0",
            ayatSelesaiText = "5"
        )

        assertFalse(result.isValid)
        assertEquals(R.string.error_ayat_mulai_minimal, result.ayatMulaiError?.resId)
    }
}
