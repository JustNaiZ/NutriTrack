package com.justnaiz.project_trmp_1.diary.products

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import android.widget.Spinner
import com.justnaiz.project_trmp_1.R

class CreateProductFragment : Fragment() {

    private var isEditMode = false
    private var editPosition = -1
    private lateinit var mealType: String
    private lateinit var currentDate: String
    private lateinit var editProduct: Product
    private var selectedUnit = "g"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        }
        requireActivity().onBackPressedDispatcher.addCallback(this, callback)

        arguments?.let { bundle ->
            isEditMode = bundle.getBoolean("is_edit", false)
            if (isEditMode) {
                editProduct = bundle.getSerializable("edit_product") as Product
                editPosition = bundle.getInt("edit_position", -1)
                mealType = bundle.getString("meal_type", "")
                currentDate = bundle.getString("current_date", "")
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_create_product, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val btnSave = view.findViewById<Button>(R.id.btnSaveProduct)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val etName = view.findViewById<EditText>(R.id.etProductName)
        val etCalories = view.findViewById<EditText>(R.id.etCalories)
        val etProtein = view.findViewById<EditText>(R.id.etProtein)
        val etFat = view.findViewById<EditText>(R.id.etFat)
        val etCarbs = view.findViewById<EditText>(R.id.etCarbs)
        val etWeight = view.findViewById<EditText>(R.id.etWeight)
        val spinnerUnit = view.findViewById<Spinner>(R.id.spinnerUnit)

        if (isEditMode) {
            etName.setText(editProduct.name)
            etCalories.setText(editProduct.calories.toString())
            etProtein.setText(editProduct.protein.toString())
            etFat.setText(editProduct.fat.toString())
            etCarbs.setText(editProduct.carbs.toString())
            etWeight.setText(editProduct.weight.toString())

            btnSave.text = getString(R.string.save_changes)
        }

        btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        val unitOptions = arrayOf(
            getString(R.string.grams),
            getString(R.string.milliliters)
        )
        val unitAdapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_item, unitOptions)
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerUnit.adapter = unitAdapter

        if (isEditMode) {
            selectedUnit = editProduct.unit
            val unitPosition = if (editProduct.unit == "g") 0 else 1
            spinnerUnit.setSelection(unitPosition)
        }

        spinnerUnit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedUnit = if (position == 0) "g" else "ml"
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        btnSave.setOnClickListener {
            try {
                val name = etName.text.toString().trim()
                val calories = etCalories.text.toString().toIntOrNull() ?: 0
                val protein = etProtein.text.toString().toDoubleOrNull() ?: 0.0
                val fat = etFat.text.toString().toDoubleOrNull() ?: 0.0
                val carbs = etCarbs.text.toString().toDoubleOrNull() ?: 0.0
                val weight = etWeight.text.toString().toIntOrNull() ?: 100

                if (name.isNotEmpty() && calories >= 0) {
                    val result = Bundle().apply {
                        putString("name", name)
                        putInt("calories", calories)
                        putDouble("protein", protein)
                        putDouble("fat", fat)
                        putDouble("carbs", carbs)
                        putInt("weight", weight)
                        putString("unit", selectedUnit)

                        if (isEditMode) {
                            putBoolean("is_edit", true)
                            putInt("edit_position", editPosition)
                            putString("meal_type", mealType)
                            putString("current_date", currentDate)
                        }
                    }

                    parentFragmentManager.setFragmentResult("new_product", result)
                    findNavController().popBackStack()

                    if (isEditMode) {
                        Toast.makeText(requireContext(), getString(R.string.product_updated),
                            Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), getString(R.string.product_created),
                            Toast.LENGTH_SHORT).show()
                    }

                } else {
                    if (name.isEmpty()) {
                        etName.error = getString(R.string.error_enter_name)
                    }
                    if (calories < 0) {
                        etCalories.error = "Калории не могут быть отрицательными"
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Ошибка при сохранении: ${e.message}",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }
}