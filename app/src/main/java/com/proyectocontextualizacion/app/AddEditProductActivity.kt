package com.proyectocontextualizacion.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.proyectocontextualizacion.app.databinding.ActivityProductFormBinding

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductFormBinding
    private var editingId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        binding = ActivityProductFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ Recupera el ID del producto (si existe)
        editingId = intent.getLongExtra("productId", -1L)

        if (editingId != -1L) {
            // 🔧 Modo Edición
            val product = ProductRepository.getProducts(this).firstOrNull { it.id == editingId }
            product?.let {
                binding.etProductName.setText(it.name)
                binding.etProductPrice.setText(it.price.toString())
                binding.etProductDescription.setText(it.description)

                // Mostrar imagen si existe
                if (!it.imageResName.isNullOrEmpty()) {
                    val resId = resources.getIdentifier(it.imageResName, "drawable", packageName)
                    if (resId != 0) binding.ivProductPreview.setImageResource(resId)
                }
            }
        }

        // 📸 Evento botón de imagen
        binding.btnPickImage.setOnClickListener {
            Toast.makeText(this, "Funcionalidad pendiente", Toast.LENGTH_SHORT).show()
        }

        // 💾 Guardar producto
        binding.btnSaveProduct.setOnClickListener {
            val name = binding.etProductName.text.toString().trim()
            val priceStr = binding.etProductPrice.text.toString().trim()
            val desc = binding.etProductDescription.text.toString().trim()

            if (name.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Nombre y precio son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = try {
                priceStr.toDouble()
            } catch (e: NumberFormatException) {
                binding.etProductPrice.error = "Precio inválido"
                return@setOnClickListener
            }

            if (editingId != -1L) {
                // 🛠 Actualizar producto existente
                ProductRepository.getProducts(this).firstOrNull { it.id == editingId }?.let {
                    it.name = name
                    it.price = price
                    it.description = desc
                    ProductRepository.updateProduct(this, it)
                    Toast.makeText(this, "Producto actualizado", Toast.LENGTH_SHORT).show()
                }
            } else {
                // 🆕 Crear nuevo producto
                val newProduct = Product(
                    name = name,
                    price = price,
                    description = desc,
                    imageResName = "ic_launcher_foreground" // Imagen por defecto
                )
                ProductRepository.addProduct(this, newProduct)
                Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }
}
