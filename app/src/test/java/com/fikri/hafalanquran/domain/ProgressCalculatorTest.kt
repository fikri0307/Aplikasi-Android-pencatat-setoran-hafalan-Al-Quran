package com.fikri.hafalanquran.domain

import com.fikri.hafalanquran.domain.model.RentangSetoran
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressCalculatorTest {

    @Test
    fun tidakAdaSetoranMengembalikanNol() {
        val kosong = emptyList<RentangSetoran>()

        assertEquals(0f, ProgressCalculator.progresSurah(1, kosong), 0.001f)
        assertEquals(0f, ProgressCalculator.progresJuz(1, kosong), 0.001f)
        assertEquals(0, ProgressCalculator.totalTerhafal(kosong))
    }

    @Test
    fun alFatihahPenuhSamaDenganSeratusPersen() {
        val setoran = listOf(RentangSetoran(nomorSurah = 1, ayatMulai = 1, ayatSelesai = 7))

        assertEquals(100f, ProgressCalculator.progresSurah(1, setoran), 0.001f)
        assertEquals(7, ProgressCalculator.totalTerhafal(setoran))
    }

    @Test
    fun satuSetoranPenuhSurahLainSamaDenganSeratusPersen() {
        // An-Nas (surah 114) terdiri dari 6 ayat
        val setoran = listOf(RentangSetoran(nomorSurah = 114, ayatMulai = 1, ayatSelesai = 6))

        assertEquals(100f, ProgressCalculator.progresSurah(114, setoran), 0.001f)
        assertEquals(6, ProgressCalculator.totalTerhafal(setoran))
    }

    @Test
    fun duaRentangTumpangTindihDigabungkanSebagaiUnion() {
        // Al-Baqarah (286 ayat): rentang 1..5 dan 3..10 -> harus dihitung 10 ayat unik
        val setoran = listOf(
            RentangSetoran(nomorSurah = 2, ayatMulai = 1, ayatSelesai = 5),
            RentangSetoran(nomorSurah = 2, ayatMulai = 3, ayatSelesai = 10)
        )

        val expectedPersen = (10f / 286f) * 100f
        assertEquals(expectedPersen, ProgressCalculator.progresSurah(2, setoran), 0.001f)
        assertEquals(10, ProgressCalculator.totalTerhafal(setoran))
    }

    @Test
    fun rentangMelintasiDuaJuzDipotongSesuaiBatasJuz() {
        // Batas Juz 1 berakhir di Al-Baqarah ayat 141; Juz 2 dimulai di Al-Baqarah ayat 142.
        // Rentang 138..145 (8 ayat) -> 4 ayat di Juz 1 (138..141) dan 4 ayat di Juz 2 (142..145).
        val setoran = listOf(
            RentangSetoran(nomorSurah = 2, ayatMulai = 138, ayatSelesai = 145)
        )

        val totalJuz1 = JuzTable.totalAyatJuz(1) // 7 + 141 = 148
        val totalJuz2 = JuzTable.totalAyatJuz(2) // 252 - 142 + 1 = 111

        assertEquals(148, totalJuz1)
        assertEquals(111, totalJuz2)
        assertEquals((4f / totalJuz1) * 100f, ProgressCalculator.progresJuz(1, setoran), 0.001f)
        assertEquals((4f / totalJuz2) * 100f, ProgressCalculator.progresJuz(2, setoran), 0.001f)
        assertEquals(8, ProgressCalculator.totalTerhafal(setoran))
    }

    @Test
    fun rentangTumpangTindihDiDalamJuzTidakDihitungGanda() {
        val setoran = listOf(
            RentangSetoran(nomorSurah = 2, ayatMulai = 138, ayatSelesai = 142),
            RentangSetoran(nomorSurah = 2, ayatMulai = 140, ayatSelesai = 145)
        )

        val totalJuz1 = JuzTable.totalAyatJuz(1)
        val totalJuz2 = JuzTable.totalAyatJuz(2)

        assertEquals((4f / totalJuz1) * 100f, ProgressCalculator.progresJuz(1, setoran), 0.001f)
        assertEquals((4f / totalJuz2) * 100f, ProgressCalculator.progresJuz(2, setoran), 0.001f)
        assertEquals(8, ProgressCalculator.totalTerhafal(setoran))
    }
}
