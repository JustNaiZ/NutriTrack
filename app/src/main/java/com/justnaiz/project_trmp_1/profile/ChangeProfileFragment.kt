package com.justnaiz.project_trmp_1.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.justnaiz.project_trmp_1.DataManager
import com.justnaiz.project_trmp_1.R

class ChangeProfileFragment : Fragment() {

    private lateinit var dataManager: DataManager
    private var currentProfile = ProfileData()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_change_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dataManager = DataManager.Companion.getInstance(requireContext())

        dataManager.loadProfile()?.let {
            currentProfile = it
        }

        val btnSave = view.findViewById<Button>(R.id.btnSaveProfile)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val etUsername = view.findViewById<EditText>(R.id.etUsername)
        val etCurrentWeight = view.findViewById<EditText>(R.id.etCurrentWeight)
        val etTargetWeight = view.findViewById<EditText>(R.id.etTargetWeight)
        val etAge = view.findViewById<EditText>(R.id.etAge)
        val etHeight = view.findViewById<EditText>(R.id.etHeight)
        val spinnerGender = view.findViewById<Spinner>(R.id.spinnerGender)
        val spinnerActivity = view.findViewById<Spinner>(R.id.spinnerActivity)
        val spinnerGoal = view.findViewById<Spinner>(R.id.spinnerGoal)
        val tvCalorieGoal = view.findViewById<TextView>(R.id.tvCalorieGoal)

        etUsername.setText(currentProfile.username)
        etCurrentWeight.setText(currentProfile.currentWeight.toString())
        etTargetWeight.setText(currentProfile.targetWeight.toString())
        etAge.setText(currentProfile.age.toString())
        etHeight.setText(currentProfile.height.toString())

        val genderOptions = arrayOf(getString(R.string.male), getString(R.string.female))
        val genderAdapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_item, genderOptions)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGender.adapter = genderAdapter

        val currentGenderIndex = if (currentProfile.gender == "male") 0 else 1
        spinnerGender.setSelection(currentGenderIndex)

        val activityOptions = arrayOf(
            getString(R.string.activity_sedentary),
            getString(R.string.activity_light),
            getString(R.string.activity_moderate),
            getString(R.string.activity_high),
            getString(R.string.activity_very_high)
        )
        val activityAdapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_item, activityOptions)
        activityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerActivity.adapter = activityAdapter

        val activityMultipliers = listOf(1.2, 1.375, 1.55, 1.725, 1.9)
        val currentActivityIndex = activityMultipliers.indexOfFirst {
            Math.abs(it - currentProfile.activityLevel) < 0.001
        }.takeIf { it != -1 } ?: 1

        spinnerActivity.setSelection(currentActivityIndex)

        val goalOptions = arrayOf(
            getString(R.string.goal_lose_weight),
            getString(R.string.goal_maintain_weight),
            getString(R.string.goal_gain_weight)
        )
        val goalAdapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_item, goalOptions)
        goalAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerGoal.adapter = goalAdapter

        val currentGoalIndex = when {
            currentProfile.dailyCalorieGoal < currentProfile.calculateDailyCalories() -> 0
            currentProfile.dailyCalorieGoal > currentProfile.calculateDailyCalories() -> 2
            else -> 1
        }
        spinnerGoal.setSelection(currentGoalIndex)

        fun updateCaloriePreview() {
            try {
                val weight = etCurrentWeight.text.toString().toDoubleOrNull() ?: currentProfile.currentWeight
                val height = etHeight.text.toString().toDoubleOrNull() ?: currentProfile.height
                val age = etAge.text.toString().toIntOrNull() ?: currentProfile.age
                val gender = if (spinnerGender.selectedItemPosition == 0) "male" else "female"
                val activityLevel = activityMultipliers[spinnerActivity.selectedItemPosition]
                val goal = when (spinnerGoal.selectedItemPosition) {
                    0 -> "lose"
                    1 -> "maintain"
                    2 -> "gain"
                    else -> "maintain"
                }

                val tempProfile = ProfileData(
                    username = currentProfile.username,
                    currentWeight = weight,
                    targetWeight = currentProfile.targetWeight,
                    age = age,
                    gender = gender,
                    activityLevel = activityLevel,
                    height = height
                )

                val calorieGoal = tempProfile.calculateCalorieGoal(goal)
                tvCalorieGoal.text = getString(R.string.recommended_calories, calorieGoal)
            } catch (e: Exception) {
                tvCalorieGoal.text = getString(R.string.enter_data_for_calculation)
            }
        }

        etCurrentWeight.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) updateCaloriePreview() }
        etHeight.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) updateCaloriePreview() }
        etAge.setOnFocusChangeListener { _, hasFocus -> if (!hasFocus) updateCaloriePreview() }
        spinnerGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateCaloriePreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinnerActivity.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateCaloriePreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        spinnerGoal.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateCaloriePreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        updateCaloriePreview()

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val currentWeight = etCurrentWeight.text.toString().toDoubleOrNull() ?: 0.0
            val targetWeight = etTargetWeight.text.toString().toDoubleOrNull() ?: 0.0
            val age = etAge.text.toString().toIntOrNull() ?: 0
            val height = etHeight.text.toString().toDoubleOrNull() ?: 170.0
            val gender = if (spinnerGender.selectedItemPosition == 0) "male" else "female"
            val activityLevel = activityMultipliers[spinnerActivity.selectedItemPosition]
            val goal = when (spinnerGoal.selectedItemPosition) {
                0 -> "lose"
                1 -> "maintain"
                2 -> "gain"
                else -> "maintain"
            }

            if (username.isNotEmpty() && currentWeight > 0 && targetWeight > 0 && age > 0 && height > 0) {
                val updatedProfile = ProfileData(
                    username = username,
                    currentWeight = currentWeight,
                    targetWeight = targetWeight,
                    age = age,
                    gender = gender,
                    activityLevel = activityLevel,
                    height = height
                )

                val calorieGoal = updatedProfile.calculateCalorieGoal(goal)
                val finalProfile = updatedProfile.copy(dailyCalorieGoal = calorieGoal)

                dataManager.saveProfile(finalProfile)

                val result = Bundle().apply {
                    putString("username", username)
                    putDouble("currentWeight", currentWeight)
                    putDouble("targetWeight", targetWeight)
                    putInt("age", age)
                    putDouble("height", height)
                    putString("gender", gender)
                    putDouble("activityLevel", activityLevel)
                    putInt("dailyCalorieGoal", calorieGoal)
                }

                parentFragmentManager.setFragmentResult("profile_data", result)

                Toast.makeText(requireContext(), getString(R.string.profile_updated_successfully),
                    Toast.LENGTH_SHORT).show()

                findNavController().popBackStack()
            } else {
                if (username.isEmpty()) etUsername.error = getString(R.string.error_enter_name)
                if (currentWeight <= 0) etCurrentWeight.error = getString(R.string.error_enter_valid_weight)
                if (targetWeight <= 0) etTargetWeight.error = getString(R.string.error_enter_valid_target_weight)
                if (age <= 0) etAge.error = getString(R.string.error_enter_valid_age)
                if (height <= 0) etHeight.error = getString(R.string.error_enter_valid_height)
            }
        }
    }
}