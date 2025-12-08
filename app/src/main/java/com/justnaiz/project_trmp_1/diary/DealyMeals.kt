package com.justnaiz.project_trmp_1.diary

import com.justnaiz.project_trmp_1.diary.products.Product
import java.io.Serializable

data class DailyMeals(
    val date: String,
    val breakfast: List<Product> = emptyList(),
    val lunch: List<Product> = emptyList(),
    val dinner: List<Product> = emptyList(),
    val snacks: List<Product> = emptyList()
) : Serializable {

    fun getTotalActualCalories(): Int {
        return breakfast.sumOf { it.getActualCalories() } +
                lunch.sumOf { it.getActualCalories() } +
                dinner.sumOf { it.getActualCalories() } +
                snacks.sumOf { it.getActualCalories() }
    }
}