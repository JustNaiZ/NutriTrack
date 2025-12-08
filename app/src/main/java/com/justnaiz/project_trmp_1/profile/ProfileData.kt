package com.justnaiz.project_trmp_1.profile

import java.io.Serializable

data class ProfileData(
    val username: String = "Anonymous",
    val currentWeight: Double = 70.0,
    val targetWeight: Double = 65.0,
    val age: Int = 25,
    val gender: String = "male",
    val activityLevel: Double = 1.2,
    val height: Double = 170.0,
    val dailyCalorieGoal: Int = 0
) : Serializable {

    // формула Миффлина-Сан Жеора
    fun calculateDailyCalories(): Int {
        val bmr = when (gender.lowercase()) {
            "male" -> {
                // Для мужчин: BMR = 10 * вес(кг) + 6.25 * рост(см) - 5 * возраст(г) + 5
                10 * currentWeight + 6.25 * height - 5 * age + 5
            }
            "female" -> {
                // Для женщин: BMR = 10 * вес(кг) + 6.25 * рост(см) - 5 * возраст(г) - 161
                10 * currentWeight + 6.25 * height - 5 * age - 161
            }
            else -> {
                // По умолчанию
                10 * currentWeight + 6.25 * height - 5 * age + 5
            }
        }

        val tdee = bmr * activityLevel

        return tdee.toInt()
    }

    fun calculateCalorieGoal(goal: String = "maintain"): Int {
        val tdee = calculateDailyCalories()

        return when (goal.lowercase()) {
            "lose" -> (tdee * 0.85).toInt()
            "gain" -> (tdee * 1.15).toInt()
            else -> tdee
        }
    }
}