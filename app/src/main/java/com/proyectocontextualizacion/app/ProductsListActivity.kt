package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyectocontextualizacion.app.databinding.ActivityProductListBinding

import androidx.recyclerview.widget.LinearLayoutManager
import com.proyectocontextualizacion.app.data.database.AppDatabase
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ProductListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductListBinding
    private lateinit var productAdapter: ProductAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()

        binding.fabAddProduct.setOnClickListener {
            startActivity(Intent(this, AddEditProductActivity::class.java))
        }


        lifecycleScope.launch {
            db.productDao().getAllProducts().collectLatest { products ->
                productAdapter.updateProducts(products)
            }
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            products = emptyList(),
            onProductClick = { product ->

                val intent = Intent(this, AddEditProductActivity::class.java).apply {
                    putExtra("productId", product.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { product ->

                showDeleteConfirmationDialog(product)
            }
        )
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(this@ProductListActivity)
            adapter = productAdapter
        }
    }

    private fun showDeleteConfirmationDialog(product: Product) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que deseas eliminar '${product.name}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    db.productDao().delete(product)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
