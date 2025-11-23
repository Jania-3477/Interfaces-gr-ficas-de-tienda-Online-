package com.proyectocontextualizacion.app.repository

import android.content.Context
import com.proyectocontextualizacion.app.data.database.AppDatabase
import com.proyectocontextualizacion.app.data.model.Product
import com.proyectocontextualizacion.app.data.model.User

class RoomRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val productDao = db.productDao()
    private val userDao = db.userDao()

    // ---------- PRODUCTOS ----------
    suspend fun insertProduct(product: Product) = productDao.insert(product)
    suspend fun updateProduct(product: Product) = productDao.update(product)
    suspend fun deleteProduct(product: Product) = productDao.delete(product)
    suspend fun getAllProducts() = productDao.getAllProducts()
    suspend fun getProductById(id: Int) = productDao.getProductById(id)

    // ---------- USUARIOS ----------
    suspend fun registerUser(user: User) = userDao.insert(user)
    suspend fun login(email: String, password: String) = userDao.login(email, password)
}
