package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.proyectocontextualizacion.R

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // encuentra el ImageView y anima su alpha (funciona sin viewBinding)
        val logo = findViewById<ImageView>(R.id.logo)
        logo.alpha = 0f
        logo.animate().alpha(1f).setDuration(1200).withEndAction {
            startActivity(Intent(this, BienvenidaActivity::class.java))
            finish()
        }
    }
}
