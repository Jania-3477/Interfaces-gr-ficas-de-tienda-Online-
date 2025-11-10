package com.proyectocontextualizacion.app.repositories

import android.content.ContentValues
import android.content.Context
import com.proyectocontextualizacion.app.DBHelper
import com.proyectocontextualizacion.app.models.User

class UserRepository(context: Context) {
    private val dbHelper = DBHelper(context)

    fun register(user: User): Boolean {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DBHelper.U_NAME, user.name)
            put(DBHelper.U_EMAIL, user.email)
            put(DBHelper.U_PASSWORD, user.password) // en prod: hash
        }
        val id = db.insert(DBHelper.T_USERS, null, values)
        return id != -1L
    }

    fun login(email: String, password: String): User? {
        val db = dbHelper.readableDatabase
        val c = db.query(DBHelper.T_USERS, null, "${DBHelper.U_EMAIL}=? AND ${DBHelper.U_PASSWORD}=?", arrayOf(email, password), null, null, null)
        return if (c.moveToFirst()) {
            val u = User(
                id = c.getInt(c.getColumnIndexOrThrow(DBHelper.U_ID)),
                name = c.getString(c.getColumnIndexOrThrow(DBHelper.U_NAME)),
                email = c.getString(c.getColumnIndexOrThrow(DBHelper.U_EMAIL)),
                password = c.getString(c.getColumnIndexOrThrow(DBHelper.U_PASSWORD))
            )
            c.close()
            u
        } else {
            c.close()
            null
        }
    }
}
