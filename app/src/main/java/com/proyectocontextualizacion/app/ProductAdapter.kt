package com.proyectocontextualizacion.app

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.compose.ui.semantics.text
import androidx.recyclerview.widget.RecyclerView
import com.proyectocontextualizacion.app.databinding.ItemProductBinding
import java.text.NumberFormat
import java.util.*

class ProductAdapter(
    private var products: List<Product>,
    private val onProductClick: (Product) -> Unit,
    private val onDeleteClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.bind(product)
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<com.proyectocontextualizacion.app.data.modelimport.Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    inner class ProductViewHolder(private val binding: ItemProductBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(product: Product) {
            binding.tvProductName.text = product.name

            // Formatear el precio como moneda local
            val format: NumberFormat = NumberFormat.getCurrencyInstance(Locale.getDefault())
            binding.tvProductPrice.text = format.format(product.price)

            // Cargar imagen desde URI
            product.imageUri?.let {
                binding.ivProductImage.setImageURI(Uri.parse(it))
            } ?: binding.ivProductImage.setImageResource(R.drawable.ic_placeholder)

            // Listeners
            binding.root.setOnClickListener { onProductClick(product) }
            binding.btnDeleteProduct.setOnClickListener { onDeleteClick(product) }
        }
    }
}
