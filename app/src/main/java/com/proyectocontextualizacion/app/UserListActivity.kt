package com.proyectocontextualizacion.app

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyectocontextualizacion.app.databinding.ActivityUserListBinding
import com.proyectocontextualizacion.app.data.database.AppDatabase
import com.proyectocontextualizacion.app.data.model.User
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UserListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserListBinding
    private lateinit var userAdapter: UserAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = "Gestión de Usuarios"

        setupRecyclerView()

        binding.fabAddUser.setOnClickListener {
            startActivity(Intent(this, AddEditUserActivity::class.java))
        }

        lifecycleScope.launch {
            db.userDao().getAllUsers().collectLatest { users ->
                userAdapter.updateUsers(users)
            }
        }
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(
            users = emptyList(),
            onUserClick = { user ->
                val intent = Intent(this, AddEditUserActivity::class.java).apply {
                    putExtra("userId", user.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { user ->
                showDeleteConfirmationDialog(user)
            }
        )
        binding.rvUsers.apply {
            layoutManager = LinearLayoutManager(this@UserListActivity)
            adapter = userAdapter
        }
    }

    private fun showDeleteConfirmationDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Eliminación")
            .setMessage("¿Estás seguro de que deseas eliminar a '${user.name}'?")
            .setPositiveButton("Eliminar") { _, _ ->
                lifecycleScope.launch {
                    db.userDao().delete(user)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
