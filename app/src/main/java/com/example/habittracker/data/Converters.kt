package com.example.habittracker.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromIntList(days: List<Int>?): String? {
        return days?.joinToString(",")
    }

    @TypeConverter
    fun toIntList(daysString: String?): List<Int>? {
        return daysString?.split(',')?.mapNotNull { it.toIntOrNull() }
    }
}