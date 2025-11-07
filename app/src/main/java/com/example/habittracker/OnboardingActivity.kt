package com.example.habittracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.habittracker.databinding.ActivityOnboardingBinding
import com.example.habittracker.ui.onboarding.GoalFragment
import com.example.habittracker.ui.onboarding.OnboardingAdapter
import com.example.habittracker.ui.onboarding.WelcomeFragment

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var adapter: OnboardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = OnboardingAdapter(this)
        binding.viewPager.adapter = adapter
        binding.viewPager.isUserInputEnabled = false

        binding.buttonNext.setOnClickListener {
            handleNextButtonClick()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val currentItem = binding.viewPager.currentItem
                if (currentItem > 0) {
                    binding.viewPager.currentItem = currentItem - 1
                } else {
                    finish()
                }
            }
        })
    }

    fun nextPage() {
        if (binding.viewPager.currentItem < adapter.itemCount - 1) {
            binding.viewPager.currentItem += 1
        } else {
            finishOnboarding()
        }
    }

    private fun handleNextButtonClick() {
        when (val currentItem = binding.viewPager.currentItem) {
            0 -> {
                val fragment = supportFragmentManager.findFragmentByTag("f$currentItem") as? WelcomeFragment
                val userName = fragment?.getUserName()
                if (userName.isNullOrEmpty()) { return }
                saveUserName(userName)
                nextPage()
            }
            1 -> {
                finishOnboardingAndOpenCreator()
            }
            else -> {
                finishOnboarding()
            }
        }
    }

    private fun saveUserName(name: String) {
        getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(Constants.KEY_USER_NAME, name).apply()
    }

    fun finishOnboardingAndOpenCreator() {
        val prefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit()
        prefs.putBoolean(Constants.KEY_ONBOARDING_COMPLETED, true)
        prefs.putBoolean(Constants.KEY_OPEN_CREATOR, true)
        prefs.apply()

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    fun finishOnboarding() {
        val prefs = getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE).edit()
        prefs.remove(Constants.KEY_OPEN_CREATOR)
        prefs.putBoolean(Constants.KEY_ONBOARDING_COMPLETED, true)
        prefs.apply()

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}