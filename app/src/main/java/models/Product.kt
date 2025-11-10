package com.proyectocontextualizacion.app.models

data class Product(
    var id: Int = 0,
    var name: String,
    var description: String? = null,
    var price: Double = 0.0,
    var stock: Int = 0,
    var image: String? = null // guarda resource name (ej. "labial_rojo") o uri
)
