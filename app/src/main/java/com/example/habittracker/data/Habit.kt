package com.example.habittracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "habits_table")
@TypeConverters(Converters::class)
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String?,

    val daysOfWeek: List<Int>, // Список дней недели (1=ПН, 7=ВС)
    val reminderTime: String? = null,

    val isArchived: Boolean = false,
    val streakCount: Int = 0,
    val lastCompletionDate: Long = 0L
)