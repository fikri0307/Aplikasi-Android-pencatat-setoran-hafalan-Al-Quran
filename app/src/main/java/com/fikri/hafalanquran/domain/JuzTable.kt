package com.fikri.hafalanquran.domain

import com.fikri.hafalanquran.domain.model.RentangSetoran

data class JuzBoundary(
    val nomorJuz: Int,
    val surahAwal: Int,
    val ayatAwal: Int
)

/**
 * Tabel statis 30 Juz berdasarkan mushaf standar Madinah (riwayat Hafs 'an 'Asim).
 * Diverifikasi silang dari:
 * - https://api.quran.com/api/v4/juzs
 * - https://api.alquran.cloud/v1/meta
 */
object JuzTable {

    const val JUMLAH_JUZ = 30

    val entries: List<JuzBoundary> = listOf(
        JuzBoundary(nomorJuz = 1, surahAwal = 1, ayatAwal = 1),
        JuzBoundary(nomorJuz = 2, surahAwal = 2, ayatAwal = 142),
        JuzBoundary(nomorJuz = 3, surahAwal = 2, ayatAwal = 253),
        JuzBoundary(nomorJuz = 4, surahAwal = 3, ayatAwal = 93),
        JuzBoundary(nomorJuz = 5, surahAwal = 4, ayatAwal = 24),
        JuzBoundary(nomorJuz = 6, surahAwal = 4, ayatAwal = 148),
        JuzBoundary(nomorJuz = 7, surahAwal = 5, ayatAwal = 82),
        JuzBoundary(nomorJuz = 8, surahAwal = 6, ayatAwal = 111),
        JuzBoundary(nomorJuz = 9, surahAwal = 7, ayatAwal = 88),
        JuzBoundary(nomorJuz = 10, surahAwal = 8, ayatAwal = 41),
        JuzBoundary(nomorJuz = 11, surahAwal = 9, ayatAwal = 93),
        JuzBoundary(nomorJuz = 12, surahAwal = 11, ayatAwal = 6),
        JuzBoundary(nomorJuz = 13, surahAwal = 12, ayatAwal = 53),
        JuzBoundary(nomorJuz = 14, surahAwal = 15, ayatAwal = 1),
        JuzBoundary(nomorJuz = 15, surahAwal = 17, ayatAwal = 1),
        JuzBoundary(nomorJuz = 16, surahAwal = 18, ayatAwal = 75),
        JuzBoundary(nomorJuz = 17, surahAwal = 21, ayatAwal = 1),
        JuzBoundary(nomorJuz = 18, surahAwal = 23, ayatAwal = 1),
        JuzBoundary(nomorJuz = 19, surahAwal = 25, ayatAwal = 21),
        JuzBoundary(nomorJuz = 20, surahAwal = 27, ayatAwal = 56),
        JuzBoundary(nomorJuz = 21, surahAwal = 29, ayatAwal = 46),
        JuzBoundary(nomorJuz = 22, surahAwal = 33, ayatAwal = 31),
        JuzBoundary(nomorJuz = 23, surahAwal = 36, ayatAwal = 28),
        JuzBoundary(nomorJuz = 24, surahAwal = 39, ayatAwal = 32),
        JuzBoundary(nomorJuz = 25, surahAwal = 41, ayatAwal = 47),
        JuzBoundary(nomorJuz = 26, surahAwal = 46, ayatAwal = 1),
        JuzBoundary(nomorJuz = 27, surahAwal = 51, ayatAwal = 31),
        JuzBoundary(nomorJuz = 28, surahAwal = 58, ayatAwal = 1),
        JuzBoundary(nomorJuz = 29, surahAwal = 67, ayatAwal = 1),
        JuzBoundary(nomorJuz = 30, surahAwal = 78, ayatAwal = 1)
    )

    fun getRentangPerSurah(nomorJuz: Int): List<RentangSetoran> {
        if (nomorJuz !in 1..JUMLAH_JUZ) return emptyList()

        val start = entries[nomorJuz - 1]
        val (endSurah, endAyat) = if (nomorJuz == JUMLAH_JUZ) {
            AyatCounts.JUMLAH_SURAH to AyatCounts.jumlahAyat(AyatCounts.JUMLAH_SURAH)
        } else {
            val next = entries[nomorJuz]
            if (next.ayatAwal > 1) {
                next.surahAwal to (next.ayatAwal - 1)
            } else {
                val prevSurah = next.surahAwal - 1
                prevSurah to AyatCounts.jumlahAyat(prevSurah)
            }
        }

        val result = mutableListOf<RentangSetoran>()
        for (surah in start.surahAwal..endSurah) {
            val mulai = if (surah == start.surahAwal) start.ayatAwal else 1
            val selesai = if (surah == endSurah) endAyat else AyatCounts.jumlahAyat(surah)
            if (mulai <= selesai) {
                result.add(
                    RentangSetoran(
                        nomorSurah = surah,
                        ayatMulai = mulai,
                        ayatSelesai = selesai
                    )
                )
            }
        }
        return result
    }

    fun totalAyatJuz(nomorJuz: Int): Int {
        return getRentangPerSurah(nomorJuz).sumOf { it.ayatSelesai - it.ayatMulai + 1 }
    }
}
