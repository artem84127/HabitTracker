package com.example.habittracker.ui.onboarding

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnboardingAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    // Определяем количество экранов в онбординге
    override fun getItemCount(): Int = 3

    // Создаем нужный фрагмент в зависимости от его позиции
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> WelcomeFragment()
            1 -> GoalFragment()
            2 -> HabitSuggestionFragment()
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}