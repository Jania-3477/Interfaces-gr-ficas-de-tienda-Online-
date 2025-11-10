package com.proyectocontextualizacion.app

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "store_db"
        private const val DB_VERSION = 1

        // Users
        const val T_USERS = "users"
        const val U_ID = "id"
        const val U_NAME = "name"
        const val U_EMAIL = "email"
        const val U_PASSWORD = "password"

        // Products
        const val T_PRODUCTS = "products"
        const val P_ID = "id"
        const val P_NAME = "name"
        const val P_DESC = "description"
        const val P_PRICE = "price"
        const val P_STOCK = "stock"
        const val P_IMAGE = "image"

        // Cart
        const val T_CART = "cart"
        const val C_ID = "id"
        const val C_PRODUCT_ID = "product_id"
        const val C_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $T_USERS(
                $U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $U_NAME TEXT NOT NULL,
                $U_EMAIL TEXT NOT NULL UNIQUE,
                $U_PASSWORD TEXT NOT NULL
            );
        """.trimIndent()

        val createProducts = """
            CREATE TABLE $T_PRODUCTS(
                $P_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $P_NAME TEXT NOT NULL,
                $P_DESC TEXT,
                $P_PRICE REAL NOT NULL,
                $P_STOCK INTEGER NOT NULL,
                $P_IMAGE TEXT
            );
        """.trimIndent()

        val createCart = """
            CREATE TABLE $T_CART(
                $C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_PRODUCT_ID INTEGER NOT NULL,
                $C_QUANTITY INTEGER NOT NULL,
                FOREIGN KEY($C_PRODUCT_ID) REFERENCES $T_PRODUCTS($P_ID)
            );
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createProducts)
        db.execSQL(createCart)


        val seed = """
            INSERT INTO $T_PRODUCTS($P_NAME,$P_DESC,$P_PRICE,$P_STOCK,$P_IMAGE) VALUES
            ('Labial Rojo','Labial mate larga duración',25000,10,'labial_rojo'),
            ('Paleta Sombras','Paleta 12 colores',45000,5,'paleta_sombras'),
            ('Base 30ml','Cobertura media',30000,8,'base_30ml');
        """.trimIndent()
        db.execSQL(seed)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $T_CART")
        db.execSQL("DROP TABLE IF EXISTS $T_PRODUCTS")
        db.execSQL("DROP TABLE IF EXISTS $T_USERS")
        onCreate(db)
    }
}