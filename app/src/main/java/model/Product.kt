package com.proyectocontextualizacion.app.data.modelimport
import androidx.room.Entity

import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Double,
    val description: String,
    var imageUri: String? = null,
    var latitude: Double? = null,
    var longitude: Double? = null
)
