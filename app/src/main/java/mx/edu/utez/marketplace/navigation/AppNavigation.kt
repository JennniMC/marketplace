package mx.edu.utez.marketplace.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.edu.utez.marketplace.ui.screens.HomeScreen
import mx.edu.utez.marketplace.ui.screens.LoginScreen
import mx.edu.utez.marketplace.ui.screens.MapaScreen
import mx.edu.utez.marketplace.ui.screens.PublicarProductoScreen
import mx.edu.utez.marketplace.viewmodel.LoginViewModel
import mx.edu.utez.marketplace.viewmodel.ProductoViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()
    val productoViewModel: ProductoViewModel = viewModel()

    val startDestination = if (loginViewModel.haySesionActiva()) "home" else "login"
    val usuarioId = loginViewModel.usuarioActual?.id ?: 0
    val usuarioNombre = loginViewModel.usuarioActual?.nombre?.ifBlank { "Comprador" } ?: "Comprador"

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    productoViewModel.cargarProductos()
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                loginViewModel = loginViewModel
            )
        }

        composable("home") {
            HomeScreen(
                usuarioActualId = usuarioId,
                usuarioActualNombre = usuarioNombre,
                productoViewModel = productoViewModel,
                onNavegarPublicar = { navController.navigate("publicar") },
                onCerrarSesion = {
                    loginViewModel.cerrarSesion()
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        composable("publicar") {
            PublicarProductoScreen(
                vendedorId = usuarioId,
                productoViewModel = productoViewModel,
                onAbrirMapa = { navController.navigate("mapa") },
                onProductoPublicado = { navController.popBackStack() },
                onCancelar = {
                    productoViewModel.limpiarFormulario()
                    navController.popBackStack()
                }
            )
        }

        composable("mapa") {
            MapaScreen(
                onUbicacionConfirmada = { latLng ->
                    productoViewModel.coordenadaPendiente = latLng
                    navController.popBackStack()
                },
                onCancelar = {
                    navController.popBackStack()
                }
            )
        }
    }
}