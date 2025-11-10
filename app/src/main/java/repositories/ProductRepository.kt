package com.proyectocontextualizacion.app.repositories

import android.content.ContentValues
import android.content.Context
import com.proyectocontextualizacion.app.DBHelper
import com.proyectocontextualizacion.app.models.Product

class ProductRepository(context: Context) {
    private val dbHelper = DBHelper(context)

    fun getAll(): List<Product> {
        val list = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val c = db.query(DBHelper.T_PRODUCTS, null, null, null, null, null, "${DBHelper.P_NAME} ASC")
        if (c.moveToFirst()) {
            do {
                list.add(
                    Product(
                        id = c.getInt(c.getColumnIndexOrThrow(DBHelper.P_ID)),
                        name = c.getString(c.getColumnIndexOrThrow(DBHelper.P_NAME)),
                        description = c.getString(c.getColumnIndexOrThrow(DBHelper.P_DESC)),
                        price = c.getDouble(c.getColumnIndexOrThrow(DBHelper.P_PRICE)),
                        stock = c.getInt(c.getColumnIndexOrThrow(DBHelper.P_STOCK)),
                        image = c.getString(c.getColumnIndexOrThrow(DBHelper.P_IMAGE))
                    )
                )
            } while (c.moveToNext())
        }
        c.close()
        return list
    }

    fun insert(product: Product): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DBHelper.P_NAME, product.name)
            put(DBHelper.P_DESC, product.description)
            put(DBHelper.P_PRICE, product.price)
            put(DBHelper.P_STOCK, product.stock)
            put(DBHelper.P_IMAGE, product.image)
        }
        return db.insert(DBHelper.T_PRODUCTS, null, values)
    }

    fun update(product: Product): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DBHelper.P_NAME, product.name)
            put(DBHelper.P_DESC, product.description)
            put(DBHelper.P_PRICE, product.price)
            put(DBHelper.P_STOCK, product.stock)
            put(DBHelper.P_IMAGE, product.image)
        }
        return db.update(DBHelper.T_PRODUCTS, values, "${DBHelper.P_ID}=?", arrayOf(product.id.toString()))
    }

    fun delete(id: Int): Int {
        val db = dbHelper.writableDatabase
        return db.delete(DBHelper.T_PRODUCTS, "${DBHelper.P_ID}=?", arrayOf(id.toString()))
    }

    fun findById(id: Int): Product? {
        val db = dbHelper.readableDatabase
        val c = db.query(DBHelper.T_PRODUCTS, null, "${DBHelper.P_ID}=?", arrayOf(id.toString()), null, null, null)
        return if (c.moveToFirst()) {
            val p = Product(
                id = c.getInt(c.getColumnIndexOrThrow(DBHelper.P_ID)),
                name = c.getString(c.getColumnIndexOrThrow(DBHelper.P_NAME)),
                description = c.getString(c.getColumnIndexOrThrow(DBHelper.P_DESC)),
                price = c.getDouble(c.getColumnIndexOrThrow(DBHelper.P_PRICE)),
                stock = c.getInt(c.getColumnIndexOrThrow(DBHelper.P_STOCK)),
                image = c.getString(c.getColumnIndexOrThrow(DBHelper.P_IMAGE))
            )
            c.close()
            p
        } else {
            c.close()
            null
        }
    }
}
