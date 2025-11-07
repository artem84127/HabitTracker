package com.example.habittracker.ui.onboarding

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.habittracker.Constants
import com.example.habittracker.OnboardingActivity
import com.example.habittracker.R
import com.example.habittracker.databinding.FragmentHabitSuggestionBinding

class HabitSuggestionFragment : Fragment() {

    private var _binding: FragmentHabitSuggestionBinding? = null
    private val binding get() = _binding!!

    private val allSuggestions = listOf(
        HabitSuggestion("Пить 1.5 литра воды", "Поддерживайте водный баланс в течение дня", "Здоровье"),
        HabitSuggestion("10 минутная зарядка", "Начните утро с легкой физической активности", "Здоровье"),
        HabitSuggestion("Читать 20 страниц", "Развивайте интеллект и словарный запас", "Саморазвитие"),
        HabitSuggestion("Учить 5 новых слов", "Пополняйте словарный запас иностранного языка", "Саморазвитие"),
        HabitSuggestion("Пробежка 2 км", "Улучшайте выносливость и здоровье сердца", "Спорт"),
        HabitSuggestion("Записывать расходы", "Возьмите под контроль личные финансы", "Финансы")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHabitSuggestionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        updateSuggestions()
    }

    private fun updateSuggestions() {
        val prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val selectedGoal = prefs.getString(Constants.KEY_SELECTED_GOAL, null)

        val relevantSuggestions = if (selectedGoal != null) {
            allSuggestions.filter { it.goalTitle == selectedGoal }
        } else {
            allSuggestions.take(3)
        }

        binding.layoutSuggestions.removeAllViews()

        relevantSuggestions.forEach { suggestion ->
            val cardView = createSuggestionCard(suggestion)
            binding.layoutSuggestions.addView(cardView)
        }

        binding.buttonCreateOwn.setOnClickListener {
            (activity as? OnboardingActivity)?.finishOnboardingAndOpenCreator()
        }
    }

    private fun createSuggestionCard(suggestion: HabitSuggestion): View {
        val inflater = LayoutInflater.from(requireContext())
        val cardView = inflater.inflate(R.layout.card_suggestion, binding.layoutSuggestions, false)

        val name = cardView.findViewById<TextView>(R.id.tv_suggestion_name)
        val description = cardView.findViewById<TextView>(R.id.tv_suggestion_description)

        name.text = suggestion.title
        description.text = suggestion.description

        cardView.setOnClickListener {
            val prefsEditor = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit()
            prefsEditor.putString(Constants.KEY_NEW_HABIT_NAME, suggestion.title)
            prefsEditor.putString(Constants.KEY_NEW_HABIT_DESCRIPTION, suggestion.description)
            prefsEditor.apply()

            (activity as? OnboardingActivity)?.finishOnboarding()
        }
        return cardView
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}