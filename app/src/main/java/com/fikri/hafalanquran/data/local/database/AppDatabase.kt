package com.fikri.hafalanquran.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.fikri.hafalanquran.data.local.dao.SetoranDao
import com.fikri.hafalanquran.data.local.dao.SurahDao
import com.fikri.hafalanquran.data.local.entity.SetoranEntity
import com.fikri.hafalanquran.data.local.entity.SurahEntity

@Database(
    entities = [SurahEntity::class, SetoranEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun surahDao(): SurahDao

    abstract fun setoranDao(): SetoranDao

    companion object {
        private const val DATABASE_NAME = "hafalan_quran.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { instance = it }
            }
        }
    }
}
