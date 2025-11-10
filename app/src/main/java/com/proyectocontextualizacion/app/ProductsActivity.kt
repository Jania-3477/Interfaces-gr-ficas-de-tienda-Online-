package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.AdapterView
import android.widget.GridView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.app.R
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ProductsActivity : AppCompatActivity() {
    private lateinit var grid: GridView
    private lateinit var adapter: ProductAdapter
    private var products = mutableListOf<Product>()
    private lateinit var btnAgregar: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_products)

        grid = findViewById(R.id.gridProductos)
        btnAgregar = findViewById(R.id.btnAgregar)

        loadData()

        adapter = ProductAdapter(this, products)
        grid.adapter = adapter

        btnAgregar.setOnClickListener {
            val i = Intent(this, AddEditProductActivity::class.java)
            startActivity(i)
        }

        grid.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val p = products[position]

            val items = arrayOf("Agregar al carrito", "Editar", "Eliminar")
            AlertDialog.Builder(this)
                .setTitle(p.name)
                .setItems(items) { _, which ->
                    when (which) {
                        0 -> {
                            ProductRepository.addToCart(this, p)
                            Toast.makeText(this, "Agregado al carrito", Toast.LENGTH_SHORT).show()
                        }
                        1 -> {
                            val intent = Intent(this, AddEditProductActivity::class.java)
                            intent.putExtra("productId", p.id)
                            startActivity(intent)
                        }
                        2 -> confirmDelete(p)
                    }
                }.show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
        adapter.notifyDataSetChanged()
    }

    private fun loadData() {
        products.clear()
        products.addAll(ProductRepository.getProducts(this))
    }

    private fun confirmDelete(p: Product) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Eliminar ${p.name}?")
            .setPositiveButton("Sí") { _, _ ->
                ProductRepository.deleteProduct(this, p.id)
                loadData()
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("No", null)
            .show()
    }

    // menú superior para ir al carrito o perfil
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_products, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_cart -> {
                startActivity(Intent(this, CartActivity::class.java))
                return true
            }
            R.id.action_profile -> {

                Toast.makeText(this, "Perfil (próximamente)", Toast.LENGTH_SHORT).show()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }
}