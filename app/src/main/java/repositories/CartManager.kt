package com.proyectocontextualizacion.app

import android.content.ContentValues
import android.content.Context
import com.proyectocontextualizacion.app.models.CartItem
import com.proyectocontextualizacion.app.DBHelper

class CartManager(context: Context) {
    private val dbHelper = DBHelper(context)

    fun addToCart(productId: Int, quantity: Int = 1) {
        val db = dbHelper.writableDatabase
        val c = db.query(DBHelper.T_CART, null, "${DBHelper.C_PRODUCT_ID}=?", arrayOf(productId.toString()), null, null, null)
        if (c.moveToFirst()) {
            val id = c.getInt(c.getColumnIndexOrThrow(DBHelper.C_ID))
            val current = c.getInt(c.getColumnIndexOrThrow(DBHelper.C_QUANTITY))
            val newQ = current + quantity
            val values = ContentValues().apply { put(DBHelper.C_QUANTITY, newQ) }
            db.update(DBHelper.T_CART, values, "${DBHelper.C_ID}=?", arrayOf(id.toString()))
        } else {
            val values = ContentValues().apply {
                put(DBHelper.C_PRODUCT_ID, productId)
                put(DBHelper.C_QUANTITY, quantity)
            }
            db.insert(DBHelper.T_CART, null, values)
        }
        c.close()
    }

    fun getCartItems(): List<CartItem> {
        val list = mutableListOf<CartItem>()
        val db = dbHelper.readableDatabase
        val c = db.query(DBHelper.T_CART, null, null, null, null, null, null)
        if (c.moveToFirst()) {
            do {
                list.add(
                    CartItem(
                        id = c.getInt(c.getColumnIndexOrThrow(DBHelper.C_ID)),
                        productId = c.getInt(c.getColumnIndexOrThrow(DBHelper.C_PRODUCT_ID)),
                        quantity = c.getInt(c.getColumnIndexOrThrow(DBHelper.C_QUANTITY))
                    )
                )
            } while (c.moveToNext())
        }
        c.close()
        return list
    }

    fun updateQuantity(cartId: Int, quantity: Int) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply { put(DBHelper.C_QUANTITY, quantity) }
        db.update(DBHelper.T_CART, values, "${DBHelper.C_ID}=?", arrayOf(cartId.toString()))
    }

    fun remove(cartId: Int) {
        val db = dbHelper.writableDatabase
        db.delete(DBHelper.T_CART, "${DBHelper.C_ID}=?", arrayOf(cartId.toString()))
    }

    fun clear() {
        val db = dbHelper.writableDatabase
        db.delete(DBHelper.T_CART, null, null)
    }
}
