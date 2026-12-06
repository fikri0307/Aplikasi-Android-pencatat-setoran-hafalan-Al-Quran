package com.fikri.hafalanquran.domain

import com.fikri.hafalanquran.domain.model.RentangSetoran

object ProgressCalculator {

    fun progresSurah(
        nomorSurah: Int,
        setoranLancar: List<RentangSetoran>
    ): Float {
        val totalAyat = AyatCounts.jumlahAyat(nomorSurah)
        if (totalAyat <= 0 || setoranLancar.isEmpty()) return 0f

        val rentangSurah = setoranLancar
            .asSequence()
            .filter { it.nomorSurah == nomorSurah }
            .mapNotNull { clampToSurah(it, totalAyat) }
            .toList()

        val jumlahUnik = hitungAyatUnik(rentangSurah)
        return (jumlahUnik.toFloat() / totalAyat) * 100f
    }

    fun progresJuz(
        nomorJuz: Int,
        setoranLancar: List<RentangSetoran>
    ): Float {
        val batasJuz = JuzTable.getRentangPerSurah(nomorJuz)
        if (batasJuz.isEmpty() || setoranLancar.isEmpty()) return 0f

        val totalAyatJuz = JuzTable.totalAyatJuz(nomorJuz)
        if (totalAyatJuz <= 0) return 0f

        val setoranPerSurah = setoranLancar.groupBy { it.nomorSurah }
        var totalUnikDalamJuz = 0

        for (segmen in batasJuz) {
            val totalAyatSurah = AyatCounts.jumlahAyat(segmen.nomorSurah)
            val kandidat = setoranPerSurah[segmen.nomorSurah].orEmpty()
            if (kandidat.isEmpty()) continue

            // Potong rentang setoran agar hanya menghitung ayat yang berada di dalam batas juz ini.
            val terpotong = kandidat.mapNotNull { item ->
                val valid = clampToSurah(item, totalAyatSurah) ?: return@mapNotNull null
                val mulai = maxOf(valid.first, segmen.ayatMulai)
                val selesai = minOf(valid.last, segmen.ayatSelesai)
                if (mulai <= selesai) mulai..selesai else null
            }
            totalUnikDalamJuz += hitungAyatUnik(terpotong)
        }

        return (totalUnikDalamJuz.toFloat() / totalAyatJuz) * 100f
    }

    fun totalTerhafal(setoranLancar: List<RentangSetoran>): Int {
        if (setoranLancar.isEmpty()) return 0

        return setoranLancar
            .groupBy { it.nomorSurah }
            .entries
            .sumOf { (nomorSurah, daftar) ->
                val totalAyat = AyatCounts.jumlahAyat(nomorSurah)
                if (totalAyat <= 0) return@sumOf 0
                val rentangValid = daftar.mapNotNull { clampToSurah(it, totalAyat) }
                hitungAyatUnik(rentangValid)
            }
    }

    private fun clampToSurah(rentang: RentangSetoran, totalAyatSurah: Int): IntRange? {
        if (totalAyatSurah <= 0 || rentang.ayatMulai > rentang.ayatSelesai) return null
        val mulai = rentang.ayatMulai.coerceAtLeast(1)
        val selesai = rentang.ayatSelesai.coerceAtMost(totalAyatSurah)
        return if (mulai <= selesai) mulai..selesai else null
    }

    private fun hitungAyatUnik(rentangList: List<IntRange>): Int {
        if (rentangList.isEmpty()) return 0

        val sorted = rentangList.sortedWith(compareBy<IntRange> { it.first }.thenBy { it.last })
        var total = 0
        var currentStart = sorted[0].first
        var currentEnd = sorted[0].last

        for (i in 1 until sorted.size) {
            val next = sorted[i]
            if (next.first <= currentEnd + 1) {
                currentEnd = maxOf(currentEnd, next.last)
            } else {
                total += currentEnd - currentStart + 1
                currentStart = next.first
                currentEnd = next.last
            }
        }
        total += currentEnd - currentStart + 1
        return total
    }
}
