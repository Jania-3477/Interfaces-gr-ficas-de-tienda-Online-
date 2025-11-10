package com.proyectocontextualizacion.app

import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.SimpleAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.proyectocontextualizacion.app.repositories.ProductRepository


private val Any.btnCheckout: Int
    get() {
        TODO()
    }
private val Any.btnClearCart: Int
    get() {
        TODO()
    }
private val Any.tvCartTotal: Int
    get() {
        TODO()
    }
private val Any.listCart: Int
    get() {
        TODO()
    }
private val Any.cart_total_format: Int
    get() {
        TODO()
    }

class CartActivity : AppCompatActivity() {

    private lateinit var cartManager: CartManager
    private lateinit var productRepo: ProductRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_cart)

        cartManager = CartManager(this)
        productRepo = ProductRepository(this)

        val lv = findViewById<ListView>(R.id.listCart)
        val tvTotal = findViewById<TextView>(R.id.tvCartTotal)
        val btnClear = findViewById<Button>(R.id.btnClearCart)
        val btnCheckout = findViewById<Button>(R.id.btnCheckout)

        fun refresh() {
            val items = cartManager.getCartItems()
            val display = items.map {
                val p = productRepo.findById(it.productId)
                mapOf(
                    "title" to (p?.name ?: "Producto"),
                    "subtitle" to "Cantidad: ${it.quantity} - Precio unit: ${p?.price ?: 0.0}",
                    "cartId" to it.id.toString()
                )
            }

            val adapter = SimpleAdapter(
                this,
                display,
                android.R.layout.simple_list_item_2,
                arrayOf("title", "subtitle"),
                intArrayOf(android.R.id.text1, android.R.id.text2)
            )
            lv.adapter = adapter

            val total = items.sumOf { it.quantity * (productRepo.findById(it.productId)?.price ?: 0.0) }

            tvTotal.text = getString(R.string.cart_total_format, total)
        }

        refresh()

        btnClear.setOnClickListener {
            cartManager.clear()
            refresh()
            Toast.makeText(this, "Carrito vacío", Toast.LENGTH_SHORT).show()
        }

        btnCheckout.setOnClickListener {
            val items = cartManager.getCartItems()
            if (items.isEmpty()) {
                Toast.makeText(this, "Carrito vacío", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            for (ci in items) {
                val p = productRepo.findById(ci.productId) ?: continue
                p.stock = (p.stock - ci.quantity).coerceAtLeast(0)
                productRepo.update(p)
            }
            cartManager.clear()
            refresh()
            Toast.makeText(this, "Compra realizada", Toast.LENGTH_SHORT).show()
        }
    }
}
