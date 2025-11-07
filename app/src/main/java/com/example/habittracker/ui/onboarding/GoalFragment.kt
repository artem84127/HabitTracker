package com.example.habittracker.ui.onboarding

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.habittracker.Constants
import com.example.habittracker.OnboardingActivity
import com.example.habittracker.R
import com.example.habittracker.databinding.FragmentGoalBinding
import com.google.android.material.card.MaterialCardView

class GoalFragment : Fragment() {

    private var _binding: FragmentGoalBinding? = null
    private val binding get() = _binding!!

    private val goals = listOf(
        Goal("Здоровье", R.drawable.ic_health),
        Goal("Саморазвитие", R.drawable.ic_self_improvement),
        Goal("Спорт", R.drawable.ic_sports),
        Goal("Финансы", R.drawable.ic_finance)
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoalBinding.inflate(inflater, container, false)

        val prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)
        val userName = prefs.getString(Constants.KEY_USER_NAME, "друг")
        binding.tvGoalTitle.text = "Отлично, $userName! Какую сферу жизни хотите улучшить?"

        binding.gridLayoutGoals.removeAllViews()

        goals.forEach { goal ->
            val cardView = createGoalCard(goal)
            binding.gridLayoutGoals.addView(cardView)
        }

        return binding.root
    }

    private fun createGoalCard(goal: Goal): View {
        val inflater = LayoutInflater.from(requireContext())
        val cardView = inflater.inflate(R.layout.card_goal, binding.gridLayoutGoals, false) as MaterialCardView

        val icon = cardView.findViewById<ImageView>(R.id.iv_goal_icon)
        val title = cardView.findViewById<TextView>(R.id.tv_goal_name)

        icon.setImageDrawable(ContextCompat.getDrawable(requireContext(), goal.iconRes))
        title.text = goal.title

        cardView.setOnClickListener {
            val prefs = requireActivity().getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit()
            prefs.putString(Constants.KEY_SELECTED_GOAL, goal.title)
            prefs.apply()

            (activity as? OnboardingActivity)?.nextPage()
        }
        return cardView
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}