package mx.edu.utez.marketplace.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.maps.model.LatLng
import mx.edu.utez.marketplace.ui.screens.LoginScreen
import mx.edu.utez.marketplace.ui.screens.MapaScreen
import mx.edu.utez.marketplace.viewmodel.LoginViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val loginViewModel: LoginViewModel = viewModel()

    val startDestination = if (loginViewModel.haySesionActiva()) "home" else "login"
    var ubicacionConfirmada by remember { mutableStateOf<LatLng?>(null) }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                loginViewModel = loginViewModel
            )
        }

        composable("home") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Sesión activa en Marketplace",
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = ubicacionConfirmada?.let {
                        "Punto de entrega elegido:\nLat: %.4f, Lng: %.4f".format(it.latitude, it.longitude)
                    } ?: "Aún no has seleccionado un punto de entrega",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { navController.navigate("mapa") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Abrir Mapa de Entrega")
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        loginViewModel.cerrarSesion()
                        ubicacionConfirmada = null
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesión")
                }
            }
        }

        composable("mapa") {
            MapaScreen(
                onUbicacionConfirmada = { latLng ->
                    ubicacionConfirmada = latLng
                    navController.popBackStack()
                },
                onCancelar = {
                    navController.popBackStack()
                }
            )
        }
    }
}