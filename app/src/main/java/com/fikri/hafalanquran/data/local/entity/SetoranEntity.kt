package com.fikri.hafalanquran.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "setoran",
    foreignKeys = [
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["nomor"],
            childColumns = ["nomorSurah"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["nomorSurah"])]
)
data class SetoranEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nomorSurah: Int,
    val ayatMulai: Int,
    val ayatSelesai: Int,
    val tanggal: Long,
    val status: StatusSetoran,
    val catatan: String = ""
)
