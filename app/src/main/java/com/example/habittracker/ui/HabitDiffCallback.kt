package com.example.habittracker.ui

import android.os.Bundle
import androidx.recyclerview.widget.DiffUtil
import com.example.habittracker.data.Habit

class HabitDiffCallback(
    private val oldList: List<Habit>,
    private val newList: List<Habit>
) : DiffUtil.Callback() {

    // Константы для определения типа изменений
    companion object {
        const val KEY_STREAK = "KEY_STREAK"
        const val KEY_NAME = "KEY_NAME"
    }

    override fun getOldListSize(): Int = oldList.size
    override fun getNewListSize(): Int = newList.size

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition].id == newList[newItemPosition].id
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        return oldList[oldItemPosition] == newList[newItemPosition]
    }

    // САМОЕ ВАЖНОЕ ИЗМЕНЕНИЕ:
    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
        val oldHabit = oldList[oldItemPosition]
        val newHabit = newList[newItemPosition]

        val diffBundle = Bundle()
        if (newHabit.streakCount != oldHabit.streakCount) {
            diffBundle.putInt(KEY_STREAK, newHabit.streakCount)
        }
        if (newHabit.name != oldHabit.name) {
            diffBundle.putString(KEY_NAME, newHabit.name)
        }
        // Здесь можно добавить другие поля, например, description

        return if (diffBundle.isEmpty) null else diffBundle
    }
}