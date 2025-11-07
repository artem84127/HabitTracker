package com.example.habittracker

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.habittracker.data.Habit
import com.example.habittracker.databinding.ActivityMainBinding
import com.example.habittracker.ui.HabitAdapter
import com.example.habittracker.ui.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var mainViewModel: MainViewModel
    private lateinit var habitAdapter: HabitAdapter
    private lateinit var notificationScheduler: NotificationScheduler

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    private val addEditHabitResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data: Intent? = result.data
            data?.let {
                val name = it.getStringExtra(Constants.EXTRA_HABIT_NAME)!!
                val description = it.getStringExtra(Constants.EXTRA_HABIT_DESCRIPTION)
                val daysOfWeek = it.getIntegerArrayListExtra(Constants.EXTRA_DAYS_OF_WEEK)?.toList() ?: (1..7).toList()
                val reminderTime = it.getStringExtra(Constants.EXTRA_REMINDER_TIME)
                val habitId = it.getIntExtra(Constants.EXTRA_HABIT_ID, -1)

                if (habitId == -1) {
                    val newHabit = Habit(name = name, description = description, daysOfWeek = daysOfWeek, reminderTime = reminderTime)
                    mainViewModel.insertHabit(newHabit)
                } else {
                    mainViewModel.applyHabitChanges(habitId, name, description, daysOfWeek, reminderTime)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        notificationScheduler = NotificationScheduler(this)
        mainViewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        setupToolbar()

        mainViewModel.allActiveHabits.observe(this) { habits ->
            habits?.let {
                habitAdapter.setData(it)
                it.forEach { habit -> notificationScheduler.scheduleNotification(habit) }
            }
        }

        binding.fabAddHabit.setOnClickListener {
            val intent = Intent(this, AddEditHabitActivity::class.java)
            addEditHabitResultLauncher.launch(intent)
        }

        checkOnboardingData()
        askForNotificationPermission()
    }

    private fun setupToolbar() {
        binding.toolbarMain.inflateMenu(R.menu.main_menu)
        binding.toolbarMain.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_archive -> {
                    startActivity(Intent(this, ArchiveActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun askForNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(mainViewModel, addEditHabitResultLauncher)
        binding.recyclerViewHabits.adapter = habitAdapter
        binding.recyclerViewHabits.layoutManager = LinearLayoutManager(this)
    }

    private fun checkOnboardingData() {
        val prefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val newHabitName = prefs.getString(Constants.KEY_NEW_HABIT_NAME, null)
        if (newHabitName != null) {
            val newHabitDescription = prefs.getString(Constants.KEY_NEW_HABIT_DESCRIPTION, null)
            val defaultDays = (1..7).toList()
            val habit = Habit(name = newHabitName, description = newHabitDescription, daysOfWeek = defaultDays)
            mainViewModel.insertHabit(habit)
            prefs.edit().remove(Constants.KEY_NEW_HABIT_NAME).remove(Constants.KEY_NEW_HABIT_DESCRIPTION).apply()
        }
        val openCreator = prefs.getBoolean(Constants.KEY_OPEN_CREATOR, false)
        if (openCreator) {
            prefs.edit().remove(Constants.KEY_OPEN_CREATOR).apply()
            binding.fabAddHabit.performClick()
        }
    }
}