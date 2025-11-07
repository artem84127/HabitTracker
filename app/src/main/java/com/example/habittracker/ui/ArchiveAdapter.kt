package com.example.habittracker.ui

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.habittracker.R
import com.example.habittracker.data.Habit

class ArchiveAdapter(
    private val viewModel: ArchiveViewModel
) : RecyclerView.Adapter<ArchiveAdapter.ViewHolder>() {

    private var habitList = emptyList<Habit>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val habitName: TextView = itemView.findViewById(R.id.tv_archive_habit_name)
        val streakInfo: TextView = itemView.findViewById(R.id.tv_archive_streak_info)
        val unarchiveButton: Button = itemView.findViewById(R.id.button_unarchive)
        val deleteButton: Button = itemView.findViewById(R.id.button_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_archive, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentHabit = habitList[position]
        holder.habitName.text = currentHabit.name
        holder.streakInfo.text = "Стрик: ${currentHabit.streakCount} дней"

        holder.unarchiveButton.setOnClickListener {
            viewModel.unarchiveHabit(currentHabit)
        }

        holder.deleteButton.setOnClickListener {
            // Показываем диалог подтверждения перед окончательным удалением
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Удалить привычку навсегда?")
                .setMessage("Это действие нельзя будет отменить. Вы уверены?")
                .setPositiveButton("Удалить") { _, _ ->
                    viewModel.deleteHabitPermanently(currentHabit)
                }
                .setNegativeButton("Отмена", null)
                .show()
        }
    }

    override fun getItemCount(): Int = habitList.size

    fun setData(newHabitList: List<Habit>) {
        // Используем DiffUtil для плавного обновления. Нужен новый DiffCallback.
        // Пока что используем простой notifyDataSetChanged для скорости.
        habitList = newHabitList
        notifyDataSetChanged()
    }
}