package com.justnaiz.project_trmp_1.diary.products

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.justnaiz.project_trmp_1.R

class ProductsAdapter(
    private var products: List<Product>,
    private val onEditClick: (Product, Int) -> Unit,
    private val onDeleteClick: (Product, Int) -> Unit
) : RecyclerView.Adapter<ProductsAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvProductName)
        val tvCalories: TextView = itemView.findViewById(R.id.tvProductCalories)
        val tvMacros: TextView = itemView.findViewById(R.id.tvProductMacros)
        val tvWeight: TextView = itemView.findViewById(R.id.tvProductWeight)
        val btnEdit: Button = itemView.findViewById(R.id.btnEditProduct)
        val btnDelete: Button = itemView.findViewById(R.id.btnDeleteProduct)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        val context = holder.itemView.context

        holder.tvName.text = product.name

        val actualCalories = product.getActualCalories()
        holder.tvCalories.text = "$actualCalories ${context.getString(R.string.calories_short)}"

        val proteinText = String.format(context.getString(R.string.macros_format),
            context.getString(R.string.protein_short), product.getActualProtein())
        val fatText = String.format(context.getString(R.string.macros_format),
            context.getString(R.string.fat_short), product.getActualFat())
        val carbsText = String.format(context.getString(R.string.macros_format),
            context.getString(R.string.carbs_short), product.getActualCarbs())

        holder.tvMacros.text = "$proteinText, $fatText, $carbsText"

        val unitText = if (product.unit == "ml") {
            context.getString(R.string.milliliters)
        } else {
            context.getString(R.string.grams)
        }

        val portionText = "${context.getString(R.string.portion)}: ${product.weight}$unitText"
        holder.tvWeight.text = portionText

        holder.btnEdit.setOnClickListener {
            onEditClick(product, position)
        }
        holder.btnDelete.setOnClickListener {
            onDeleteClick(product, position)
        }
    }

    override fun getItemCount() = products.size

    fun updateProducts(newProducts: List<Product>) {
        this.products = newProducts
        notifyDataSetChanged()
    }
}