package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnEntrar = findViewById<MaterialButton>(R.id.btnEntrar)

        btnEntrar.setOnClickListener {
            val email = etEmail.text?.toString() ?: ""
            val password = etPassword.text?.toString() ?: ""
            if (email.isNotBlank() && password.isNotBlank()) {
                startActivity(Intent(this, PerfilActivity::class.java))
                finish()
            } else {
                if (email.isBlank()) etEmail.error = "Requerido"
                if (password.isBlank()) etPassword.error = "Requerido"
            }
        }
    }
}
