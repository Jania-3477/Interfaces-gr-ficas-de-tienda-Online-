package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyectocontextualizacion.app.databinding.ActivityLoginBinding

import com.proyectocontextualizacion.app.data.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) { db.userDao().login(email, pass) }
                if (user != null) {
                    val i = Intent(this@LoginActivity, ProductListActivity::class.java)
                    i.putExtra("role", user.role)
                    startActivity(i)
                    finish()
                } else {
                    runOnUiThread { Toast.makeText(this@LoginActivity, "Credenciales inválidas", Toast.LENGTH_SHORT).show() }
                }
            }
        }
    }
}
