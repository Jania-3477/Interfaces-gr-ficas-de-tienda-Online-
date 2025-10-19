package com.proyectocontextualizacion.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun NavGraph(startDestination: String = "splash") {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable("splash") { /* Pantalla Splash */ }
        composable("bienvenida") { /* Pantalla Bienvenida */ }
        composable("registro") { /* Pantalla Registro */ }
        composable("login") { /* Pantalla Login */ }
        composable("perfil") { /* Pantalla Perfil */ }
    }
}
