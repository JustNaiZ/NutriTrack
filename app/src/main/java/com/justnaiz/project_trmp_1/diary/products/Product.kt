package com.justnaiz.project_trmp_1.diary.products

import java.io.Serializable

data class Product(
    val name: String,
    val calories: Int,
    val protein: Double,
    val fat: Double,
    val carbs: Double,
    val weight: Int,
    val unit: String = "g"
) : Serializable {

    fun getActualCalories(): Int { return (calories * weight / 100.0).toInt() }
    fun getActualProtein(): Double = protein * weight / 100.0
    fun getActualFat(): Double = fat * weight / 100.0
    fun getActualCarbs(): Double = carbs * weight / 100.0
}