package com.proyectocontextualizacion.app

import com.proyectocontextualizacion.app.data.model.Product

object CartManager {
    private val items = mutableListOf<Product>()
    fun addToCart(p: Product) { items.add(p) }
    fun removeFromCart(p: Product) { items.remove(p) }
    fun getItems(): List<Product> = items.toList()
    fun clear() = items.clear()
    fun total(): Double = items.sumOf { it.price }
}
