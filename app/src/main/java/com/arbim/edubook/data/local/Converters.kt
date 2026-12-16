package com.arbim.edubook.data.local

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromReadingStatus(status: ReadingStatus): String = status.name

    @TypeConverter
    fun toReadingStatus(name: String): ReadingStatus =
        ReadingStatus.entries.find { it.name == name } ?: ReadingStatus.BELUM_DIBACA
}
