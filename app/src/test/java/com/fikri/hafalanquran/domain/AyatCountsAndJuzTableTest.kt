package com.fikri.hafalanquran.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AyatCountsAndJuzTableTest {

    @Test
    fun jumlahSurahHarus114() {
        assertEquals(114, AyatCounts.counts.size)
    }

    @Test
    fun totalAyatSeluruhSurahHarus6236() {
        assertEquals(6236, AyatCounts.counts.sum())
    }

    @Test
    fun totalAyatSeluruh30JuzHarus6236() {
        assertEquals(30, JuzTable.entries.size)
        val totalDariJuz = (1..30).sumOf { JuzTable.totalAyatJuz(it) }
        assertEquals(6236, totalDariJuz)
    }
}
