package com.example.habittracker

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.example.habittracker.data.Habit
import com.example.habittracker.databinding.ActivityAddEditHabitBinding
import com.example.habittracker.ui.AddEditHabitViewModel
import com.google.android.material.chip.Chip
import java.util.Calendar

class AddEditHabitActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditHabitBinding
    private lateinit var viewModel: AddEditHabitViewModel
    private var currentHabitId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditHabitBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AddEditHabitViewModel::class.java]
        currentHabitId = intent.getIntExtra(Constants.EXTRA_HABIT_ID, -1)

        setupListeners()

        if (currentHabitId != -1) {
            binding.toolbar.title = "Редактировать привычку"
            viewModel.loadHabit(currentHabitId)
            viewModel.habit.observe(this) { habit ->
                habit?.let { populateUI(it) }
            }
        } else {
            binding.toolbar.title = "Новая привычка"
            binding.chipGroupDays.children.forEach { (it as? Chip)?.isChecked = true }
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.buttonSave.setOnClickListener { saveHabit() }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            binding.tvReminderTime.isVisible = isChecked
        }

        binding.tvReminderTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
            val currentMinute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(this, { _, hourOfDay, minute ->
                binding.tvReminderTime.text = String.format("%02d:%02d", hourOfDay, minute)
            }, currentHour, currentMinute, true).show()
        }
    }

    private fun populateUI(habit: Habit) {
        binding.etHabitName.setText(habit.name)
        binding.etHabitDescription.setText(habit.description)

        binding.chipGroupDays.children.forEachIndexed { index, view ->
            (view as? Chip)?.isChecked = habit.daysOfWeek.contains(index + 1)
        }

        if (habit.reminderTime != null) {
            binding.switchNotifications.isChecked = true
            binding.tvReminderTime.text = habit.reminderTime
            binding.tvReminderTime.isVisible = true
        } else {
            binding.switchNotifications.isChecked = false
            binding.tvReminderTime.isVisible = false
        }
    }

    private fun saveHabit() {
        val habitName = binding.etHabitName.text.toString().trim()
        val habitDescription = binding.etHabitDescription.text.toString().trim()

        val selectedDays = binding.chipGroupDays.children.mapIndexedNotNull { index, view ->
            if ((view as? Chip)?.isChecked == true) index + 1 else null
        }.toList()

        val reminderTime = if (binding.switchNotifications.isChecked) {
            binding.tvReminderTime.text.toString()
        } else {
            null
        }

        if (habitName.isEmpty()) {
            binding.tilHabitName.error = "Название не может быть пустым"
            return
        }
        if (selectedDays.isEmpty()) {
            Toast.makeText(this, "Выберите хотя бы один день недели", Toast.LENGTH_SHORT).show()
            return
        }

        val resultIntent = Intent()
        resultIntent.putExtra(Constants.EXTRA_HABIT_NAME, habitName)
        resultIntent.putExtra(Constants.EXTRA_HABIT_DESCRIPTION, habitDescription)
        resultIntent.putIntegerArrayListExtra(Constants.EXTRA_DAYS_OF_WEEK, ArrayList(selectedDays))
        resultIntent.putExtra(Constants.EXTRA_REMINDER_TIME, reminderTime)

        if (currentHabitId != -1) {
            resultIntent.putExtra(Constants.EXTRA_HABIT_ID, currentHabitId)
        }

        setResult(Activity.RESULT_OK, resultIntent)
        finish()
    }
}