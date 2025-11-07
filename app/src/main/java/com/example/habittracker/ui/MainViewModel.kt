package com.example.habittracker.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.habittracker.data.AppDatabase
import com.example.habittracker.data.Habit
import com.example.habittracker.data.HabitDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val habitDao: HabitDao
    val allActiveHabits: LiveData<List<Habit>>

    init {
        habitDao = AppDatabase.getDatabase(application).habitDao()
        allActiveHabits = habitDao.getAllActiveHabits().asLiveData()
    }

    fun insertHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.insertHabit(habit)
        }
    }

    fun updateHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.updateHabit(habit)
        }
    }

    fun applyHabitChanges(habitId: Int, newName: String, newDescription: String?, newDays: List<Int>, newTime: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val originalHabit = habitDao.getHabitById(habitId)
            if (originalHabit != null) {
                val updatedHabit = originalHabit.copy(
                    name = newName,
                    description = newDescription,
                    daysOfWeek = newDays,
                    reminderTime = newTime
                )
                habitDao.updateHabit(updatedHabit)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.deleteHabit(habit)
        }
    }

    fun archiveHabit(habit: Habit) {
        viewModelScope.launch(Dispatchers.IO) {
            habitDao.archiveHabit(habit.id)
        }
    }

    fun onHabitCompleted(habit: Habit) {
        val today = Calendar.getInstance()
        val lastCompletion = Calendar.getInstance().apply {
            timeInMillis = habit.lastCompletionDate
        }

        if (isSameDay(today, lastCompletion)) {
            return
        }

        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        val newStreak = if (isSameDay(yesterday, lastCompletion)) {
            habit.streakCount + 1
        } else {
            1
        }

        val updatedHabit = habit.copy(
            streakCount = newStreak,
            lastCompletionDate = today.timeInMillis
        )
        updateHabit(updatedHabit)
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}