package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.app.R


class BienvenidaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bienvenida)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegistro = findViewById<Button>(R.id.btnRegistro)

        btnLogin.setOnClickListener {

            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnRegistro.setOnClickListener {

            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

}
