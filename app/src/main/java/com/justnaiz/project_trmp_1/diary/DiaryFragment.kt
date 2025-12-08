package com.justnaiz.project_trmp_1.diary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import android.widget.EditText
import android.widget.Toast
import com.justnaiz.project_trmp_1.DataManager
import com.justnaiz.project_trmp_1.R
import com.justnaiz.project_trmp_1.diary.products.Product

class DiaryFragment : Fragment() {

    private var waterConsumed = 0
    private val dailyWaterGoal = 3000
    private lateinit var currentDate: String
    private lateinit var dataManager: DataManager
    private lateinit var tvProteinTotal: TextView
    private lateinit var tvFatTotal: TextView
    private lateinit var tvCarbsTotal: TextView
    private lateinit var btnRemoveWater: Button

    companion object {
        val dailyMealsMap = mutableMapOf<String, DailyMeals>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataManager = DataManager.Companion.getInstance(requireContext())

        initializeCurrentDate()
        loadDailyMealsData()

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                dataManager.saveDailyMeals(dailyMealsMap)
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun initializeCurrentDate() {
        currentDate = dataManager.loadSelectedDate()

        if (currentDate.isEmpty()) {
            currentDate = dataManager.getSafeCurrentDate()
            dataManager.saveSelectedDate(currentDate)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_diary, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvProteinTotal = view.findViewById(R.id.tvProteinTotal)
        tvFatTotal = view.findViewById(R.id.tvFatTotal)
        tvCarbsTotal = view.findViewById(R.id.tvCarbsTotal)
        btnRemoveWater = view.findViewById(R.id.btnRemoveWater)

        updateDateHeader()
        updateNutritionInfo()
        updateMealsDisplay()
        setupButtonListeners(view)
        setupWaterTracker(view)
    }

    override fun onResume() {
        super.onResume()

        val savedDate = dataManager.loadSelectedDate()
        if (savedDate != currentDate) {
            currentDate = savedDate
        }

        loadDailyMealsData()
        updateDateHeader()
        updateNutritionInfo()
        updateMealsDisplay()
    }

    override fun onPause() {
        super.onPause()
        dataManager.saveDailyMeals(dailyMealsMap)
    }

    private fun setupWaterTracker(view: View) {
        val etWaterInput = view.findViewById<EditText>(R.id.etWaterInput)
        val btnAddWater = view.findViewById<Button>(R.id.btnAddWater)
        val tvWaterProgress = view.findViewById<TextView>(R.id.tvWaterProgress)

        waterConsumed = dataManager.loadWaterConsumption(currentDate)
        updateWaterProgress(tvWaterProgress)

        btnAddWater.setOnClickListener {
            val waterToAdd = etWaterInput.text.toString().toIntOrNull() ?: 0
            if (waterToAdd > 0) {
                waterConsumed += waterToAdd
                updateWaterProgress(tvWaterProgress)
                etWaterInput.text.clear()

                dataManager.saveWaterConsumption(currentDate, waterConsumed)
            } else {
                etWaterInput.error = getString(R.string.enter_valid_amount)
            }
        }

        btnRemoveWater.setOnClickListener {
            val waterToRemove = etWaterInput.text.toString().toIntOrNull() ?: 0
            if (waterToRemove > 0) {
                if (waterConsumed >= waterToRemove) {
                    waterConsumed -= waterToRemove
                    updateWaterProgress(tvWaterProgress)
                    etWaterInput.text.clear()

                    dataManager.saveWaterConsumption(currentDate, waterConsumed)
                } else {
                    Toast.makeText(requireContext(),
                        getString(R.string.cannot_remove_more_than_consumed),
                        Toast.LENGTH_SHORT).show()
                }
            } else {
                etWaterInput.error = getString(R.string.enter_valid_amount)
            }
        }
    }

    private fun updateWaterProgress(textView: TextView?) {
        textView?.text = getString(R.string.water_progress, waterConsumed, dailyWaterGoal)
    }

    private fun loadDailyMealsData() {
        val savedMeals = dataManager.loadDailyMeals()
        dailyMealsMap.clear()
        dailyMealsMap.putAll(savedMeals)

        if (!dailyMealsMap.containsKey(currentDate)) {
            dailyMealsMap[currentDate] = DailyMeals(currentDate)
        }
    }

    private fun updateDateHeader() {
        val tvDate = view?.findViewById<TextView>(R.id.tvDate)

        val displayDate = dataManager.formatDateForDisplay(currentDate)
        val today = dataManager.formatDateForDisplay(dataManager.getSafeCurrentDate())

        val displayText = if (currentDate == dataManager.normalizeDate(today)) {
            getString(R.string.today_date, displayDate)
        } else {
            displayDate
        }

        tvDate?.text = displayText
    }

    private fun updateNutritionInfo() {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)
        val consumedCalories = currentMeals.getTotalActualCalories()

        val totalNutrition = calculateTotalActualNutrition(currentMeals)

        val profileData = dataManager.loadProfile()
        val dailyCalorieGoal = profileData.dailyCalorieGoal

        view?.findViewById<TextView>(R.id.tvCaloriesProgress)?.text =
            getString(R.string.calories_progress, consumedCalories, dailyCalorieGoal)

        tvProteinTotal.text = getString(R.string.protein_total, totalNutrition.protein)
        tvFatTotal.text = getString(R.string.fat_total, totalNutrition.fat)
        tvCarbsTotal.text = getString(R.string.carbs_total, totalNutrition.carbs)
    }

    private fun updateMealsDisplay() {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)

        updateMealProductsText(
            view?.findViewById(R.id.tvBreakfastProducts),
            currentMeals.breakfast
        )
        updateMealProductsText(
            view?.findViewById(R.id.tvLunchProducts),
            currentMeals.lunch
        )
        updateMealProductsText(
            view?.findViewById(R.id.tvDinnerProducts),
            currentMeals.dinner
        )
        updateMealProductsText(
            view?.findViewById(R.id.tvSnacksProducts),
            currentMeals.snacks
        )
    }

    private fun updateMealProductsText(textView: TextView?, products: List<Product>) {
        textView?.let { tv ->
            if (products.isNotEmpty()) {
                val productNames = products.joinToString(", ") { it.name }
                if (productNames.length > 30) {
                    tv.text = productNames.take(27) + "..."
                } else {
                    tv.text = productNames
                }
                tv.visibility = View.VISIBLE
            } else {
                tv.visibility = View.GONE
            }
        }
    }

    private fun setupButtonListeners(view: View) {
        view.findViewById<Button>(R.id.btnAddBreakfast).setOnClickListener {
            navigateToMealProducts("breakfast")
        }

        view.findViewById<Button>(R.id.btnAddLunch).setOnClickListener {
            navigateToMealProducts("lunch")
        }

        view.findViewById<Button>(R.id.btnAddDinner).setOnClickListener {
            navigateToMealProducts("dinner")
        }

        view.findViewById<Button>(R.id.btnAddSnacks).setOnClickListener {
            navigateToMealProducts("snacks")
        }
    }

    private fun navigateToMealProducts(mealType: String) {
        val bundle = Bundle().apply {
            putString("meal_type", mealType)
            putString("current_date", currentDate)
        }
        findNavController().navigate(R.id.navigation_meal_products, bundle)
    }

    private fun calculateTotalActualNutrition(dailyMeals: DailyMeals): NutritionTotal {
        var totalProtein = 0.0
        var totalFat = 0.0
        var totalCarbs = 0.0

        totalProtein += dailyMeals.breakfast.sumOf { it.getActualProtein() }
        totalFat += dailyMeals.breakfast.sumOf { it.getActualFat() }
        totalCarbs += dailyMeals.breakfast.sumOf { it.getActualCarbs() }

        totalProtein += dailyMeals.lunch.sumOf { it.getActualProtein() }
        totalFat += dailyMeals.lunch.sumOf { it.getActualFat() }
        totalCarbs += dailyMeals.lunch.sumOf { it.getActualCarbs() }

        totalProtein += dailyMeals.dinner.sumOf { it.getActualProtein() }
        totalFat += dailyMeals.dinner.sumOf { it.getActualFat() }
        totalCarbs += dailyMeals.dinner.sumOf { it.getActualCarbs() }

        totalProtein += dailyMeals.snacks.sumOf { it.getActualProtein() }
        totalFat += dailyMeals.snacks.sumOf { it.getActualFat() }
        totalCarbs += dailyMeals.snacks.sumOf { it.getActualCarbs() }

        return NutritionTotal(
            protein = roundToDecimal(totalProtein),
            fat = roundToDecimal(totalFat),
            carbs = roundToDecimal(totalCarbs)
        )
    }

    private fun roundToDecimal(value: Double): Double {
        return Math.round(value * 10.0) / 10.0
    }

    data class NutritionTotal(
        val protein: Double,
        val fat: Double,
        val carbs: Double
    )
}