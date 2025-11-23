package com.proyectocontextualizacion.app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import com.example.proyectocontextualizacion.app.R

private val Any.activity_perfil: Any
    get() {
        TODO()
    }
private val Any.btnEditProfile: Int
    get() {
        TODO()
    }
private val Any.tvUserName: Int
    get() {
        TODO()
    }

class PerfilActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val tvNombre = findViewById<TextView>(R.id.tvUserName)
        val btnEditar = findViewById<Button>(R.id.btnEditProfile)

        tvNombre.text = "Bienvenida, Usuaria 💄"

        btnEditar.setOnClickListener {
            Toast.makeText(this, "Funcionalidad de edición próximamente", Toast.LENGTH_SHORT).show()
        }
    }
}
