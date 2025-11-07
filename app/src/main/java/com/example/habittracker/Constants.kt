package com.example.habittracker

object Constants {
    // Имя файла SharedPreferences
    const val PREFS_NAME = "app_prefs"

    // Ключи для SharedPreferences
    const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    const val KEY_USER_NAME = "user_name"
    const val KEY_SELECTED_GOAL = "selected_goal"
    const val KEY_NEW_HABIT_NAME = "new_habit_name"
    const val KEY_NEW_HABIT_DESCRIPTION = "new_habit_description"
    const val KEY_OPEN_CREATOR = "open_creator_after_onboarding"

    // Ключи для каналов уведомлений
    const val NOTIFICATION_CHANNEL_ID = "habit_channel"
    const val NOTIFICATION_CHANNEL_NAME = "Habit Reminders"

    // Ключи для передачи данных в Intent
    const val EXTRA_HABIT_NAME = "HABIT_NAME"
    const val EXTRA_HABIT_ID = "HABIT_ID"
    // --- ДОБАВЬТЕ ЭТИ СТРОКИ ---
    const val EXTRA_HABIT_DESCRIPTION = "EXTRA_HABIT_DESCRIPTION"
    const val EXTRA_DAYS_OF_WEEK = "EXTRA_DAYS_OF_WEEK"
    const val EXTRA_REMINDER_TIME = "EXTRA_REMINDER_TIME"
    // -------------------------
}