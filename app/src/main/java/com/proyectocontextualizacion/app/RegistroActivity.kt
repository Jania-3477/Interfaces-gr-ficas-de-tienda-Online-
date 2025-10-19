package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        val etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnRegistrar = findViewById<MaterialButton>(R.id.btnRegistrar)

        btnRegistrar.setOnClickListener {
            if ((etNombre.text?.isNotBlank() == true)
                && (etEmail.text?.isNotBlank() == true)
                && (etPassword.text?.isNotBlank() == true)) {

                // en este mockup vamos a la pantalla de login
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            } else {
                if (etNombre.text.isNullOrBlank()) etNombre.error = "Requerido"
                if (etEmail.text.isNullOrBlank()) etEmail.error = "Requerido"
                if (etPassword.text.isNullOrBlank()) etPassword.error = "Requerido"
            }
        }
    }
}
