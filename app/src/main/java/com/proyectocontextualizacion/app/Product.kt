package com.proyectocontextualizacion.app

data class Product(

    var id: Long = System.currentTimeMillis(),
    var name: String,
    var price: Double,
    var description: String,
    val stock: Int = 0,
    val imageResName: String?
)