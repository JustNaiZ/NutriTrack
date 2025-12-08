package com.justnaiz.project_trmp_1.profile

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import java.util.*
import android.widget.RadioGroup
import android.widget.RadioButton
import androidx.appcompat.app.AppCompatDelegate
import com.justnaiz.project_trmp_1.DataManager
import com.justnaiz.project_trmp_1.R

class ProfileFragment : Fragment() {

    private lateinit var dataManager: DataManager
    private var profileData = ProfileData()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataManager = DataManager.Companion.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dataManager = DataManager.Companion.getInstance(requireContext())
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataManager = DataManager.Companion.getInstance(requireContext())

        val savedProfile = dataManager.loadProfile()
        savedProfile?.let {
            profileData = it
        }

        updateProfileInfo()
        setupButtonListeners(view)

        setupLanguageSwitch(view)
        setupThemeSelector(view)
    }

    private fun setupButtonListeners(view: View) {
        val btnChangeProfile = view.findViewById<Button>(R.id.btnChangeProfile)
        val btnRestart = view.findViewById<Button>(R.id.btnRestart)

        btnChangeProfile.setOnClickListener {
            findNavController().navigate(R.id.navigation_change_profile)
        }

        btnRestart.setOnClickListener {
            requireActivity().recreate()
        }
    }

    private fun updateProfileInfo() {
        val tvUsername = view?.findViewById<TextView>(R.id.tvUsername)
        val tvCurrentWeight = view?.findViewById<TextView>(R.id.tvCurrentWeight)
        val tvTargetWeight = view?.findViewById<TextView>(R.id.tvTargetWeight)
        val tvAge = view?.findViewById<TextView>(R.id.tvAge)
        val tvHeight = view?.findViewById<TextView>(R.id.tvHeight)
        val tvGender = view?.findViewById<TextView>(R.id.tvGender)
        val tvCalorieGoal = view?.findViewById<TextView>(R.id.tvCalorieGoal)
        val tvActivityLevel = view?.findViewById<TextView>(R.id.tvActivityLevel)
        val tvGoal = view?.findViewById<TextView>(R.id.tvGoal)

        tvUsername?.text = profileData.username
        tvCurrentWeight?.text = getString(
            R.string.current_weight,
            profileData.currentWeight)
        tvTargetWeight?.text = getString(
            R.string.target_weight,
            profileData.targetWeight)
        tvAge?.text = getString(R.string.age_display, profileData.age)
        tvHeight?.text = getString(R.string.height_display, profileData.height)

        val genderDisplay = if (profileData.gender == "male") {
            getString(R.string.male)
        } else {
            getString(R.string.female)
        }
        tvGender?.text = getString(R.string.gender_display, genderDisplay)

        tvCalorieGoal?.text = getString(
            R.string.daily_calorie_goal,
            profileData.dailyCalorieGoal)

        val activityDisplay = getActivityLevelDisplay(profileData.activityLevel)
        tvActivityLevel?.text = getString(R.string.activity_level, activityDisplay)
        val baseCalories = profileData.calculateDailyCalories()
        val goalDisplay = when {
            profileData.dailyCalorieGoal < baseCalories -> getString(R.string.goal_lose)
            profileData.dailyCalorieGoal > baseCalories -> getString(R.string.goal_gain)
            else -> getString(R.string.goal_maintain)
        }
        tvGoal?.text = getString(R.string.goal_display, goalDisplay)
    }

    private fun getActivityLevelDisplay(activityLevel: Double): String {
        return when {
            Math.abs(activityLevel - 1.2) < 0.001 -> getString(R.string.activity_sedentary)
            Math.abs(activityLevel - 1.375) < 0.001 -> getString(R.string.activity_light)
            Math.abs(activityLevel - 1.55) < 0.001 -> getString(R.string.activity_moderate)
            Math.abs(activityLevel - 1.725) < 0.001 -> getString(R.string.activity_high)
            Math.abs(activityLevel - 1.9) < 0.001 -> getString(R.string.activity_very_high)
            else -> getString(R.string.activity_moderate)
        }
    }

    private fun setupLanguageSwitch(view: View) {
        val switchLanguage = view.findViewById<SwitchCompat>(R.id.switchLanguage)

        val currentLocale = getCurrentLocale(requireContext())
        switchLanguage.isChecked = currentLocale.language == "en"

        switchLanguage.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                setAppLocale(requireContext(), "en")
            } else {
                setAppLocale(requireContext(), "ru")
            }
        }
    }

    private fun setAppLocale(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources: Resources = context.resources
        val configuration: Configuration = resources.configuration
        configuration.setLocale(locale)
        resources.updateConfiguration(configuration, resources.displayMetrics)

        val sharedPreferences = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        sharedPreferences.edit().putString("app_language", languageCode).apply()
    }

    private fun getCurrentLocale(context: Context): Locale {
        val sharedPreferences = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedLanguage = sharedPreferences.getString("app_language", "ru")
        return Locale(savedLanguage ?: "ru")
    }

    private fun setupThemeSelector(view: View) {
        val radioLight = view.findViewById<RadioButton>(R.id.radioLight)
        val radioDark = view.findViewById<RadioButton>(R.id.radioDark)
        val btnApplyTheme = view.findViewById<Button>(R.id.btnApplyTheme)

        val sharedPreferences = requireContext()
            .getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val savedTheme = sharedPreferences.getString("app_theme", "light") ?: "light"

        if (savedTheme == "dark") {
            radioDark.isChecked = true
        } else {
            radioLight.isChecked = true
        }

        btnApplyTheme.setOnClickListener {
            val selectedTheme = if (radioDark.isChecked) "dark" else "light"
            sharedPreferences.edit().putString("app_theme", selectedTheme).apply()

            if (selectedTheme == "dark") {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }

            requireActivity().recreate()
        }
    }
}