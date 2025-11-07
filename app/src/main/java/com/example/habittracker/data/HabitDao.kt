package com.example.habittracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("UPDATE habits_table SET isArchived = 1 WHERE id = :habitId")
    suspend fun archiveHabit(habitId: Int)

    @Query("SELECT * FROM habits_table WHERE id = :habitId")
    suspend fun getHabitById(habitId: Int): Habit?

    @Query("SELECT * FROM habits_table WHERE isArchived = 0 ORDER BY id ASC")
    fun getAllActiveHabits(): Flow<List<Habit>>

    // НОВЫЙ МЕТОД: Получает все привычки, у которых флаг isArchived = 1
    @Query("SELECT * FROM habits_table WHERE isArchived = 1 ORDER BY id ASC")
    fun getAllArchivedHabits(): Flow<List<Habit>>

    // НОВЫЙ МЕТОД: Меняет флаг isArchived на 0 для восстановления
    @Query("UPDATE habits_table SET isArchived = 0 WHERE id = :habitId")
    suspend fun unarchiveHabit(habitId: Int)
}