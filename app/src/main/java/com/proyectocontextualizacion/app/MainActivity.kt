package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Nos lleva directo a Splash
        startActivity(Intent(this, SplashActivity::class.java))
        finish()
    }
}
