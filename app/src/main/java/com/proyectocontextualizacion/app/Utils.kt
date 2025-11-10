package com.proyectocontextualizacion.app

import android.util.Patterns

object Utils {
    fun isEmailValid(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isPasswordStrong(password: String): Boolean {

        return password.length >= 6
    }

    fun formatCurrency(value: Double): String {
        return String.format("$%,.0f", value)
    }
}