package com.example.habittracker.ui

import android.app.AlertDialog
import android.content.Intent
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.AddEditHabitActivity
import com.example.habittracker.R
import com.example.habittracker.data.Habit
import java.util.Calendar
import com.example.habittracker.Constants

class HabitAdapter(
    private val viewModel: MainViewModel,
    private val editLauncher: ActivityResultLauncher<Intent>
) : RecyclerView.Adapter<HabitAdapter.ViewHolder>() {

    private var habitList = emptyList<Habit>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitName: TextView = itemView.findViewById(R.id.textView_habit_name)
        val streak: TextView = itemView.findViewById(R.id.textView_streak)
        val completeButton: ImageView = itemView.findViewById(R.id.button_complete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_habit, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            super.onBindViewHolder(holder, position, payloads)
        } else {
            val bundle = payloads[0] as Bundle
            for (key in bundle.keySet()) {
                when (key) {
                    HabitDiffCallback.KEY_STREAK -> {
                        holder.streak.text = "🔥 ${bundle.getInt(key)} days"
                        // Запускаем анимацию только при обновлении стрика
                        holder.completeButton.setImageResource(R.drawable.avd_circle_to_check)
                        (holder.completeButton.drawable as? AnimatedVectorDrawable)?.start()
                    }
                    HabitDiffCallback.KEY_NAME -> {
                        holder.habitName.text = bundle.getString(key)
                    }
                }
            }
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentHabit = habitList[position]
        holder.habitName.text = currentHabit.name
        holder.streak.text = "🔥 ${currentHabit.streakCount} days"

        val isCompletedToday = isHabitCompletedToday(currentHabit)

        if (isCompletedToday) {
            holder.completeButton.setImageResource(R.drawable.ic_check_circle_filled)
        } else {
            holder.completeButton.setImageResource(R.drawable.ic_circle_outline)
        }

        holder.completeButton.setOnClickListener {
            // Перепроверяем состояние, чтобы избежать двойных кликов
            if (!isHabitCompletedToday(habitList[position])) {
                viewModel.onHabitCompleted(currentHabit)
            }
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, AddEditHabitActivity::class.java)
            // ИСПРАВЛЕННАЯ СТРОКА:
            intent.putExtra(Constants.EXTRA_HABIT_ID, currentHabit.id)
            editLauncher.launch(intent)
        }

        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Архивировать привычку?")
                .setMessage("Вы уверены, что хотите архивировать \"${currentHabit.name}\"?")
                .setPositiveButton("Архивировать") { _, _ -> viewModel.archiveHabit(currentHabit) }
                .setNegativeButton("Отмена", null)
                .show()
            true
        }
    }

    override fun getItemCount(): Int = habitList.size

    fun setData(newHabitList: List<Habit>) {
        val diffCallback = HabitDiffCallback(habitList, newHabitList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        habitList = newHabitList
        diffResult.dispatchUpdatesTo(this)
    }

    private fun isHabitCompletedToday(habit: Habit): Boolean {
        val today = Calendar.getInstance()
        val lastCompletion = Calendar.getInstance().apply { timeInMillis = habit.lastCompletionDate }
        return isSameDay(today, lastCompletion)
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}