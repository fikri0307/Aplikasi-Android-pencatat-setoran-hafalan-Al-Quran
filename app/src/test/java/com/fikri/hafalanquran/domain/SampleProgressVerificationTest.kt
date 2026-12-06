package com.fikri.hafalanquran.domain

import com.fikri.hafalanquran.domain.model.RentangSetoran
import org.junit.Assert.assertEquals
import org.junit.Test

class SampleProgressVerificationTest {

    @Test
    fun contohVerifikasiTigaSetoranMenghasilkanAngkaSesuaiHitunganManual() {
        // Contoh 1: Al-Fatihah (1) ayat 1-7 Lancar -> 7 ayat unik (Surah 1 = 100%)
        // Contoh 2: Al-Baqarah (2) ayat 1-10 dan 5-20 Lancar (tumpang tindih) -> 20 ayat unik (Surah 2 = 20/286 = 6.99%)
        // Contoh 3: An-Naba (78) ayat 1-40 Lancar -> 40 ayat unik (Surah 78 = 100%, Juz 30 total 564 ayat -> 40/564 = 7.09%)
        // Catatan: setoran Perlu Diulang TIDAK masuk input setoranLancar.
        val setoranLancar = listOf(
            RentangSetoran(nomorSurah = 1, ayatMulai = 1, ayatSelesai = 7),
            RentangSetoran(nomorSurah = 2, ayatMulai = 1, ayatSelesai = 10),
            RentangSetoran(nomorSurah = 2, ayatMulai = 5, ayatSelesai = 20),
            RentangSetoran(nomorSurah = 78, ayatMulai = 1, ayatSelesai = 40)
        )

        assertEquals(67, ProgressCalculator.totalTerhafal(setoranLancar))
        assertEquals(100f, ProgressCalculator.progresSurah(1, setoranLancar), 0.01f)
        assertEquals((20f / 286f) * 100f, ProgressCalculator.progresSurah(2, setoranLancar), 0.01f)
        assertEquals(100f, ProgressCalculator.progresSurah(78, setoranLancar), 0.01f)

        // Juz 1: total 148 ayat (Al-Fatihah 7 + Al-Baqarah 1..141), terhafal 7 + 20 = 27 ayat -> 27/148 = 18.24%
        assertEquals(148, JuzTable.totalAyatJuz(1))
        assertEquals((27f / 148f) * 100f, ProgressCalculator.progresJuz(1, setoranLancar), 0.01f)

        // Juz 30: total 564 ayat (An-Naba 78:1 s/d An-Nas 114:6), terhafal 40 ayat -> 40/564 = 7.09%
        assertEquals(564, JuzTable.totalAyatJuz(30))
        assertEquals((40f / 564f) * 100f, ProgressCalculator.progresJuz(30, setoranLancar), 0.01f)
    }
}
