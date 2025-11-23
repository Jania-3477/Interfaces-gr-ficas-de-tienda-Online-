package com.proyectocontextualizacion.app

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.proyectocontextualizacion.app.databinding.ActivityAddEditUserBinding
import com.google.android.gms.location.LocationServices
import com.proyectocontextualizacion.app.data.database.AppDatabase
import com.proyectocontextualizacion.app.data.model.User

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

class AddEditUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditUserBinding
    private val db by lazy { AppDatabase.getDatabase(this) }

    private var currentLat: Double? = null
    private var currentLng: Double? = null
    private var editingUserId: Int? = null

    private val requestLocationPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) getLastLocation() else Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingUserId = intent.getIntExtra("userId", -1).takeIf { it != -1 }

        setupListeners()

        if (editingUserId != null) {
            title = "Editar Usuario"
            loadUserData(editingUserId!!)
        } else {
            title = "Añadir Usuario"
        }
    }

    private fun setupListeners() {
        binding.btnGetUserLocation.setOnClickListener { checkLocationPermissionAndGet() }
        binding.btnSaveUser.setOnClickListener { saveUser() }
    }

    private fun loadUserData(id: Int) {
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) { db.userDao().getUserById(id) }
            user?.let {
                binding.etUserName.setText(it.name)
                binding.etUserEmail.setText(it.email)
                currentLat = it.latitude
                currentLng = it.longitude
                updateLocationText()
            }
        }
    }

    private fun checkLocationPermissionAndGet() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            getLastLocation()
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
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
        } catch (ex: SecurityException) {
            // No debería ocurrir gracias a la comprobación de permisos, pero es una buena práctica
        }
    }

    private fun updateLocationText() {
        binding.tvUserLocation.text = if (currentLat != null && currentLng != null) {
            String.format(Locale.US, "Ubicación: Lat: %.4f, Lng: %.4f", currentLat, currentLng)
        } else {
            "Ubicación: no registrada"
        }
    }

    private fun saveUser() {
        val name = binding.etUserName.text.toString().trim()
        val email = binding.etUserEmail.text.toString().trim()

        if (name.isEmpty()) {
            binding.etUserName.error = "El nombre es obligatorio"
            return
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etUserEmail.error = "Correo electrónico inválido"
            return
        }

        val userToSave = User(
            id = editingUserId ?: 0,
            name = name,
            email = email,
            latitude = currentLat,
            longitude = currentLng
        )

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (editingUserId == null) {
                    db.userDao().insert(userToSave)
                } else {
                    db.userDao().update(userToSave)
                }
            }
            Toast.makeText(this@AddEditUserActivity, "Usuario guardado con éxito", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
