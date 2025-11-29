package com.justnaiz.project_trmp_1.diary.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.justnaiz.project_trmp_1.DataManager
import com.justnaiz.project_trmp_1.R
import com.justnaiz.project_trmp_1.diary.DailyMeals
import com.justnaiz.project_trmp_1.diary.DiaryFragment

class MealProductsFragment : Fragment() {

    private lateinit var mealType: String
    private lateinit var currentDate: String
    private lateinit var dataManager: DataManager
    private val dailyMealsMap = DiaryFragment.Companion.dailyMealsMap

    private lateinit var productsRecyclerView: RecyclerView
    private lateinit var noProductsText: TextView
    private lateinit var adapter: ProductsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dataManager = DataManager.Companion.getInstance(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_products, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mealType = arguments?.getString("meal_type") ?: "breakfast"
        currentDate = arguments?.getString("current_date") ?: ""

        currentDate = dataManager.normalizeDate(currentDate)

        setupViews(view)
        setupProductListener()
        updateProductsList()

        updateTitleWithDate(view)
    }

    override fun onResume() {
        super.onResume()
        updateProductsList()
    }

    override fun onPause() {
        super.onPause()
        dataManager.saveDailyMeals(dailyMealsMap)
    }

    private fun updateTitleWithDate(view: View) {
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val mealTypeText = when (mealType) {
            "breakfast" -> getString(R.string.breakfast_products)
            "lunch" -> getString(R.string.lunch_products)
            "dinner" -> getString(R.string.dinner_products)
            "snacks" -> getString(R.string.snacks_products)
            else -> getString(R.string.title_products)
        }

        val displayDate = dataManager.formatDateForDisplay(currentDate)
        tvTitle.text = "$mealTypeText - $displayDate"
    }

    private fun setupViews(view: View) {
        val btnCreateProduct = view.findViewById<Button>(R.id.btnCreateProduct)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        productsRecyclerView = view.findViewById(R.id.recyclerViewProducts)
        noProductsText = view.findViewById(R.id.tvNoProducts)

        setupRecyclerView()

        btnCreateProduct.setOnClickListener {
            findNavController().navigate(R.id.navigation_create_product)
        }

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupRecyclerView() {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)
        val mealProducts = when (mealType) {
            "breakfast" -> currentMeals.breakfast
            "lunch" -> currentMeals.lunch
            "dinner" -> currentMeals.dinner
            "snacks" -> currentMeals.snacks
            else -> emptyList()
        }

        adapter = ProductsAdapter(
            mealProducts,
            onEditClick = { product, position ->
                showEditProductDialog(product, position)
            },
            onDeleteClick = { product, position ->
                deleteProductFromMeal(product, position)
            }
        )
        productsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        productsRecyclerView.adapter = adapter
    }

    private fun deleteProductFromMeal(product: Product, position: Int) {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)

        val updatedMeals = when (mealType) {
            "breakfast" -> {
                val newBreakfast = currentMeals.breakfast.toMutableList()
                newBreakfast.removeAt(position)
                currentMeals.copy(breakfast = newBreakfast)
            }
            "lunch" -> {
                val newLunch = currentMeals.lunch.toMutableList()
                newLunch.removeAt(position)
                currentMeals.copy(lunch = newLunch)
            }
            "dinner" -> {
                val newDinner = currentMeals.dinner.toMutableList()
                newDinner.removeAt(position)
                currentMeals.copy(dinner = newDinner)
            }
            "snacks" -> {
                val newSnacks = currentMeals.snacks.toMutableList()
                newSnacks.removeAt(position)
                currentMeals.copy(snacks = newSnacks)
            }
            else -> currentMeals
        }

        dailyMealsMap[currentDate] = updatedMeals
        updateProductsList()
        dataManager.saveDailyMeals(dailyMealsMap)

        Toast.makeText(requireContext(), "${product.name} ${getString(R.string.deleted)}",
            Toast.LENGTH_SHORT).show()
    }

    private fun showEditProductDialog(product: Product, position: Int) {
        val bundle = Bundle().apply {
            putBoolean("is_edit", true)
            putSerializable("edit_product", product)
            putInt("edit_position", position)
            putString("meal_type", mealType)
            putString("current_date", currentDate)
            putString("unit", product.unit)
        }
        findNavController().navigate(R.id.navigation_create_product, bundle)
    }

    private fun setupProductListener() {
        parentFragmentManager.setFragmentResultListener("new_product", viewLifecycleOwner) { requestKey, result ->
            if (requestKey == "new_product") {
                try {
                    val isEdit = result.getBoolean("is_edit", false)

                    if (isEdit) {
                        val editPosition = result.getInt("edit_position", -1)
                        val mealType = result.getString("meal_type") ?: ""

                        val unit = result.getString("unit", "g")

                        val updatedProduct = Product(
                            name = result.getString("name", ""),
                            calories = result.getInt("calories", 0),
                            protein = result.getDouble("protein", 0.0),
                            fat = result.getDouble("fat", 0.0),
                            carbs = result.getDouble("carbs", 0.0),
                            weight = result.getInt("weight", 100),
                            unit = unit
                        )

                        if (updatedProduct.name.isNotEmpty() && editPosition != -1) {
                            updateProductInMeal(mealType, updatedProduct, editPosition)
                            updateProductsList()
                            dataManager.saveDailyMeals(dailyMealsMap)
                        }
                    } else {
                        val unit = result.getString("unit", "g")

                        val product = Product(
                            name = result.getString("name", ""),
                            calories = result.getInt("calories", 0),
                            protein = result.getDouble("protein", 0.0),
                            fat = result.getDouble("fat", 0.0),
                            carbs = result.getDouble("carbs", 0.0),
                            weight = result.getInt("weight", 100),
                            unit = unit
                        )

                        if (product.name.isNotEmpty()) {
                            addProductToMeal(mealType, product)
                            updateProductsList()
                            dataManager.saveDailyMeals(dailyMealsMap)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun addProductToMeal(mealType: String, product: Product) {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)

        val updatedMeals = when (mealType) {
            "breakfast" -> {
                val newBreakfast = currentMeals.breakfast.toMutableList()
                newBreakfast.add(product)
                currentMeals.copy(breakfast = newBreakfast)
            }
            "lunch" -> {
                val newLunch = currentMeals.lunch.toMutableList()
                newLunch.add(product)
                currentMeals.copy(lunch = newLunch)
            }
            "dinner" -> {
                val newDinner = currentMeals.dinner.toMutableList()
                newDinner.add(product)
                currentMeals.copy(dinner = newDinner)
            }
            "snacks" -> {
                val newSnacks = currentMeals.snacks.toMutableList()
                newSnacks.add(product)
                currentMeals.copy(snacks = newSnacks)
            }
            else -> currentMeals
        }

        dailyMealsMap[currentDate] = updatedMeals
        dataManager.saveDailyMeals(dailyMealsMap)
    }

    private fun updateProductsList() {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)
        val mealProducts = when (mealType) {
            "breakfast" -> currentMeals.breakfast
            "lunch" -> currentMeals.lunch
            "dinner" -> currentMeals.dinner
            "snacks" -> currentMeals.snacks
            else -> emptyList()
        }

        if (::adapter.isInitialized) {
            adapter.updateProducts(mealProducts)
        } else {
            setupRecyclerView()
        }

        if (mealProducts.isEmpty()) {
            noProductsText.visibility = View.VISIBLE
            productsRecyclerView.visibility = View.GONE
        } else {
            noProductsText.visibility = View.GONE
            productsRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun updateProductInMeal(mealType: String, product: Product, position: Int) {
        val currentMeals = dailyMealsMap[currentDate] ?: DailyMeals(currentDate)

        val updatedMeals = when (mealType) {
            "breakfast" -> {
                val newBreakfast = currentMeals.breakfast.toMutableList()
                if (position < newBreakfast.size) {
                    newBreakfast[position] = product
                }
                currentMeals.copy(breakfast = newBreakfast)
            }
            "lunch" -> {
                val newLunch = currentMeals.lunch.toMutableList()
                if (position < newLunch.size) {
                    newLunch[position] = product
                }
                currentMeals.copy(lunch = newLunch)
            }
            "dinner" -> {
                val newDinner = currentMeals.dinner.toMutableList()
                if (position < newDinner.size) {
                    newDinner[position] = product
                }
                currentMeals.copy(dinner = newDinner)
            }
            "snacks" -> {
                val newSnacks = currentMeals.snacks.toMutableList()
                if (position < newSnacks.size) {
                    newSnacks[position] = product
                }
                currentMeals.copy(snacks = newSnacks)
            }
            else -> currentMeals
        }

        dailyMealsMap[currentDate] = updatedMeals

        dataManager.saveDailyMeals(dailyMealsMap)
    }
}