package com.example.habittracker.ui.onboarding

import androidx.annotation.DrawableRes

// Описывает одну категорию (цель) на втором экране
data class Goal(
    val title: String,
    @DrawableRes val iconRes: Int // Ссылка на иконку в drawable
)

// Описывает одно предложение привычки на третьем экране
data class HabitSuggestion(
    val title: String,
    val description: String,
    val goalTitle: String // К какой цели относится
)