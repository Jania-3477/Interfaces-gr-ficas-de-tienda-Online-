package com.proyectocontextualizacion.app

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.setText
import androidx.compose.ui.semantics.text
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.proyectocontextualizacion.app.data.database.AppDatabase
import com.proyectocontextualizacion.app.data.model.Product
import com.proyectocontextualizacion.app.databinding.ActivityAddEditProductBinding
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.text.format

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditProductBinding
    private val db by lazy { AppDatabase.getDatabase(this) }

    private var currentImageUri: Uri? = null
    private var currentLat: Double? = null
    private var currentLng: Double? = null
    private var editingProductId: Int? = null

    // --- Activity Result Launchers (Forma moderna y segura) ---

    private val takePhotoLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentImageUri?.let { binding.ivPreview.setImageURI(it) }
        } else {
            Toast.makeText(this, "Captura de foto cancelada", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            getLastLocation()
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingProductId = intent.getIntExtra("productId", -1).takeIf { it != -1 }

        setupListeners()

        if (editingProductId != null) {
            title = "Editar Producto"
            loadProductData(editingProductId!!)
        } else {
            title = "Añadir Producto"
        }
    }

    private fun setupListeners() {
        binding.btnTakePhoto.setOnClickListener { checkCameraPermissionAndOpen() }
        binding.btnGetLocation.setOnClickListener { checkLocationPermissionAndGet() }
        binding.btnSave.setOnClickListener { saveProduct() }
    }

    private fun loadProductData(id: Int) {
        lifecycleScope.launch {
            val product = withContext(Dispatchers.IO) { db.productDao().getProductById(id) }
            product?.let {
                binding.etName.setText(it.name)
                binding.etDescription.setText(it.description)
                binding.etPrice.setText(it.price.toString())
                it.imageUri?.let { uriString ->
                    currentImageUri = Uri.parse(uriString)
                    binding.ivPreview.setImageURI(currentImageUri)
                }
                currentLat = it.latitude
                currentLng = it.longitude
                updateLocationText()
            }
        }
    }

    // --- Cámara ---
    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "product_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MyAppProducts")
            }
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri == null) {
            Toast.makeText(this, "No se pudo crear el archivo de imagen", Toast.LENGTH_SHORT).show()
            return
        }
        currentImageUri = uri
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).putExtra(MediaStore.EXTRA_OUTPUT, uri)
        takePhotoLauncher.launch(intent)
    }

    // --- Ubicación ---
    private fun checkLocationPermissionAndGet() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
                getLastLocation()
            }
            else -> {
                requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun getLastLocation() {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        currentLat = location.latitude
                        currentLng = location.longitude
                        updateLocationText()
                    } else {
                        Toast.makeText(this, "No se pudo obtener la ubicación. Activa el GPS.", Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error al obtener ubicación: ${it.message}", Toast.LENGTH_LONG).show()
                }
        } catch (ex: SecurityException) {
            // Esto no debería pasar si ya verificamos el permiso, pero es buena práctica
            Toast.makeText(this, "Permiso de ubicación no concedido.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateLocationText() {
        binding.tvLocation.text = if (currentLat != null && currentLng != null) {
            String.format(androidx.compose.ui.text.intl.Locale.US, "Ubicación: Lat: %.4f, Lng: %.4f", currentLat, currentLng)
        } else {
            "Ubicación: no registrada"
        }
    }

    // --- Guardado ---
    private fun saveProduct() {
        val name = binding.etName.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val price = binding.etPrice.text.toString().toDoubleOrNull()

        if (name.isEmpty()) {
            binding.etName.error = "El nombre es obligatorio"
            return
        }
        if (price == null) {
            binding.etPrice.error = "El precio es inválido"
            return
        }

        val productToSave = Product(
            id = editingProductId ?: 0, // Si es nuevo, Room ignora el 0 y autogenera
            name = name,
            description = description,
            price = price,
            imageUri = currentImageUri?.toString(),
            latitude = currentLat,
            longitude = currentLng
        )

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (editingProductId == null) {
                    db.productDao().insert(productToSave)
                } else {
                    db.productDao().update(productToSave)
                }
            }
            Toast.makeText(this@AddEditProductActivity, "Producto guardado con éxito", Toast.LENGTH_SHORT).show()
            finish() // Volver a la lista
        }
    }
}

class ActivityAddEditProductBinding {

}
