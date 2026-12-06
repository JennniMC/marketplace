package mx.edu.utez.marketplace.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            Text("Pantalla Login (en construcción)")
        }
        composable("home") {
            Text("Pantalla Home (en construcción)")
        }
        composable("agregar") {
            Text("Pantalla Agregar Producto (en construcción)")
        }
        composable("mapa") {
            Text("Pantalla Mapa (en construcción)")
        }
    }
}