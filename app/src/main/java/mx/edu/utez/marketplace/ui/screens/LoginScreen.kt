package mx.edu.utez.marketplace.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.marketplace.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val primario = Color(0xFF1E3A8A)
    val acento = Color(0xFF16A34A)

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color(0xFF0F172A),
        unfocusedTextColor = Color(0xFF0F172A),
        focusedLabelColor = primario,
        unfocusedLabelColor = Color(0xFF475569),
        focusedBorderColor = primario,
        unfocusedBorderColor = Color(0xFF94A3B8),
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF8FAFC)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Marketplace",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = primario
            )

            Spacer(modifier = Modifier.height(6.dp))

            val subtitulo = when (loginViewModel.modoPantalla) {
                1 -> "Crea tu cuenta nueva"
                2 -> "Recupera tu contraseña"
                else -> "Compra y vende cerca de ti"
            }
            Text(text = subtitulo, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF334155))

            Spacer(modifier = Modifier.height(24.dp))

            if (loginViewModel.modoPantalla == 1) {
                OutlinedTextField(
                    value = loginViewModel.nombre,
                    onValueChange = { loginViewModel.nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            OutlinedTextField(
                value = loginViewModel.email,
                onValueChange = { loginViewModel.email = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                colors = coloresCampo,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (loginViewModel.modoPantalla != 2) {
                OutlinedTextField(
                    value = loginViewModel.password,
                    onValueChange = { loginViewModel.password = it },
                    label = { Text("Contraseña") },
                    singleLine = true,
                    colors = coloresCampo,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (loginViewModel.modoPantalla == 1 || loginViewModel.modoPantalla == 2) {
                OutlinedTextField(
                    value = loginViewModel.palabraSecreta,
                    onValueChange = { loginViewModel.palabraSecreta = it },
                    label = { Text("Palabra secreta de seguridad") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            if (loginViewModel.modoPantalla == 2) {
                OutlinedTextField(
                    value = loginViewModel.nuevaPassword,
                    onValueChange = { loginViewModel.nuevaPassword = it },
                    label = { Text("Nueva contraseña") },
                    singleLine = true,
                    colors = coloresCampo,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            loginViewModel.errorMessage?.let {
                Text(text = it, color = Color(0xFFDC2626), style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(10.dp))
            }

            loginViewModel.successMessage?.let {
                Text(text = it, color = acento, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (loginViewModel.isLoading) {
                CircularProgressIndicator(color = primario)
            } else {
                Button(
                    onClick = {
                        when (loginViewModel.modoPantalla) {
                            1 -> loginViewModel.registrarUsuario(onLoginSuccess)
                            2 -> loginViewModel.recuperarCuenta()
                            else -> loginViewModel.iniciarSesion(onLoginSuccess)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = acento, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = when (loginViewModel.modoPantalla) {
                            1 -> "Registrarme"
                            2 -> "Restablecer contraseña"
                            else -> "Iniciar sesión"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (loginViewModel.modoPantalla == 0) {
                    TextButton(onClick = {
                        loginViewModel.modoPantalla = 2
                        loginViewModel.errorMessage = null
                        loginViewModel.successMessage = null
                    }) {
                        Text("¿Olvidaste tu contraseña?", color = Color(0xFF475569))
                    }

                    TextButton(onClick = {
                        loginViewModel.modoPantalla = 1
                        loginViewModel.errorMessage = null
                        loginViewModel.successMessage = null
                    }) {
                        Text("¿No tienes cuenta? Regístrate aquí", color = primario, fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    TextButton(onClick = {
                        loginViewModel.modoPantalla = 0
                        loginViewModel.errorMessage = null
                    }) {
                        Text("Volver a iniciar sesión", color = primario, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}