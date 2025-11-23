package com.proyectocontextualizacion.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectocontextualizacion.app.databinding.ActivityCartBinding
import com.proyectocontextualizacion.app.databinding.ActivityCartBinding

class CartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCartBinding
    private lateinit var adapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ProductAdapter(
            onEdit = {}, // no editar desde carrito
            onDelete = { p -> CartManager.removeFromCart(p); refresh() },
            onClick = {}
        )
        binding.root.layoutManager = LinearLayoutManager(this)
        binding.root.adapter = adapter

        binding.btnClearCart.setOnClickListener { CartManager.clear(); refresh() }
        binding.btnCheckout.setOnClickListener {
            // Acción de pago simulada
            CartManager.clear()
            refresh()
            Toast.makeText(this, "Compra realizada", Toast.LENGTH_SHORT).show()
        }
        refresh()
    }

    private fun ProductAdapter(
        onEdit: () -> Unit,
        onDelete: Any,
        onClick: () -> Unit
    ): ProductAdapter {
        TODO("Not yet implemented")
    }

    private fun refresh() {
        val items = CartManager.getItems()
        adapter.submitList(items)
        binding.tvCartTotal.text = "Total: \$${String.format("%.2f", CartManager.total())}"
    }
}
