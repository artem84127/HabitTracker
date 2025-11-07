package com.example.habittracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.AppDatabase
import com.example.habittracker.data.Habit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ArchiveViewModel(application: Application) : AndroidViewModel(application) {

    private val habitDao = AppDatabase.getDatabase(application).habitDao()

    // LiveData (реактивный контейнер), который будет хранить список архивированных привычек
    val archivedHabits = habitDao.getAllArchivedHabits().asLiveData()

    // Функция для восстановления привычки
    fun unarchiveHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.unarchiveHabit(habit.id)
        }
    }

    // Функция для окончательного удаления привычки
    fun deleteHabitPermanently(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.deleteHabit(habit)
        }
    }
}