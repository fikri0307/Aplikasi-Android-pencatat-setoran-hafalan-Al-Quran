package com.fikri.hafalanquran.data.local.database

import androidx.room.TypeConverter
import com.fikri.hafalanquran.data.local.entity.StatusSetoran

class Converters {

    @TypeConverter
    fun fromStatusSetoran(status: StatusSetoran): String = status.name

    @TypeConverter
    fun toStatusSetoran(value: String): StatusSetoran = StatusSetoran.valueOf(value)
}
