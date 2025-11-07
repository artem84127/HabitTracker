package com.example.habittracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.AppDatabase
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditHabitViewModel(application: Application) : AndroidViewModel(application) {

    private val habitDao: HabitDao = AppDatabase.getDatabase(application).habitDao()

    private val _habit = MutableLiveData<Habit?>()
    val habit: LiveData<Habit?> = _habit

    fun loadHabit(habitId: Int) {
        viewModelScope.launch {
            _habit.value = withContext(Dispatchers.IO) {
                habitDao.getHabitById(habitId)
            }
        }
    }

    // Этот метод не используется напрямую, но может пригодиться.
    // Обновление идет через MainActivity -> MainViewModel.
    fun updateHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.updateHabit(habit)
        }
    }
}