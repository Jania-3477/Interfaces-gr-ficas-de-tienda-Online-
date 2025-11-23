package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnIrBienvenida.setOnClickListener {
            // startActivity(Intent(this, UserListActivity::class.java))
            // Descomentar cuando UserListActivity esté creada
        }

        binding.root.setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }
    }
}
