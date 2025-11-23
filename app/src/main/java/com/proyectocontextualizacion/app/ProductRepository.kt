package com.proyectocontextualizacion.app

import android.content.Context
import com.proyectocontextualizacion.app.ProductRepository.getProducts
import com.proyectocontextualizacion.app.ProductRepository.saveProducts
import org.json.JSONArray
import org.json.JSONObject

object ProductRepository {
    private const val PREFS = "tryon_prefs"
    private const val KEY_PRODUCTS = "products"
    private const val KEY_CART = "cart"

    private var productsCache: MutableList<Product>? = null
    private var cartCache: MutableList<Product>? = null

    fun getProducts(context: Context): MutableList<Product> {
        if (productsCache != null) return productsCache!!
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PRODUCTS, null)
        productsCache = mutableListOf()

        if (raw == null) {
            val demo = listOf(

                Product(
                    name = "Base Líquida Fit Me",
                    price = 150.50,
                    description = "Base de maquillaje con efecto mate y cobertura media, 30ml.",
                    imageResName = "base"
                ),
                Product(
                    name = "Labial SuperStay",
                    price = 99.90,
                    description = "Labial líquido indeleble de larga duración, color rojo pasión.",
                    imageResName = "labial"
                ),
                Product(
                    name = "Paleta de Sombras Nudes",
                    price = 250.0,
                    description = "12 tonos neutros con acabados mate y satinado para cualquier ocasión.",
                    imageResName = "sombras"
                ),
                Product(
                    name = "Máscara de Pestañas Sky High",
                    price = 180.0,
                    description = "Logra un volumen y una longitud sin límites, a prueba de agua.",
                    imageResName = "pest"
                ),
                Product(
                    name = "Delineador Líquido Tattoo",
                    price = 120.0,
                    description = "Delineador negro intenso de punta fina para trazos precisos y de larga duración.",
                    imageResName = "deadline"
                ),
                Product(
                    name = "Rubor en Polvo 'Peach'",
                    price = 85.0,
                    description = "Rubor compacto en tono durazno con un acabado satinado y natural.",
                    imageResName = "rubor"
                )
            )

            productsCache!!.addAll(demo)
            saveProducts(context)
        } else {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val p = Product(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    price = o.getDouble("price"),
                    description = o.getString("description"),
                    imageResName = if (o.has("imageResName") && !o.isNull("imageResName")) o.getString(
                        "imageResName"
                    ) else null
                )
                productsCache!!.add(p)
            }
        }
        return productsCache!!
    }

    fun saveProducts(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = JSONArray()
        productsCache?.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("price", p.price)
            o.put("description", p.description)
            o.put("imageResName", p.imageResName)
            arr.put(o)
        }
        prefs.edit().putString(KEY_PRODUCTS, arr.toString()).apply()
    }

    fun addProduct(context: Context, product: Product) {
        val list = getProducts(context)
        product.id = System.currentTimeMillis()
        list.add(0, product)
        saveProducts(context)
    }

    fun updateProduct(context: Context, product: Product) {
        val list = getProducts(context)
        val idx = list.indexOfFirst { it.id == product.id }
            list[idx] = product
            saveProducts(context)
        }
    }

    fun deleteProduct(context: Context, productId: Long) {
        val list = getProducts(context)
        val idx = list.indexOfFirst { it.id == productId }
        if (idx >= 0) {
            list.removeAt(idx)
            saveProducts(context)
        }
    }


    fun getCart(context: Context): MutableList<Product> {
        if (context != null) return context!! as MutableList<Product>
        val prefs = context.getSharedPreferences(context, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CART, null)
        context = mutableListOf()
        if (raw != null) {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val p = Product(
                    id = o.getLong("id"),
                    name = o.getString("name"),
                    price = o.getDouble("price"),
                    description = o.getString("description"),
                    imageResName = if (o.has("imageResName") && !o.isNull("imageResName")) o.getString(
                        "imageResName"
                    ) else null
                )
                context!!.add(p)
            }
        }
        return context!!
    }

    fun saveCart(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = JSONArray()
        cartCache?.forEach { p ->
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("price", p.price)
            o.put("description", p.description)
            o.put("imageResName", p.imageResName)
            arr.put(o)
        }
        prefs.edit().putString(KEY_CART, arr.toString()).apply()
    }

    fun addToCart(context: Context, product: Product) {
        val cart = getCart(context)
        cart.add(product)
        saveCart(context)
    }

    fun removeFromCart(context: Context, productId: Long) {
        val cart = getCart(context)
        val idx = cart.indexOfFirst { it.id == productId }
        if (idx >= 0) {
            cart.removeAt(idx)
            saveCart(context)
        }
    }

    fun clearCart(context: Context) {
        cartCache = mutableListOf()
        saveCart(context)
    }
}