package mx.edu.utez.marketplace.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import mx.edu.utez.marketplace.data.model.Usuario
import mx.edu.utez.marketplace.data.repository.AuthRepository

class LoginViewModel : ViewModel() {

    var nombre by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var esModoRegistro by mutableStateOf(false)

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var usuarioActual by mutableStateOf<Usuario?>(null)
    var tokenSesion by mutableStateOf<String?>(null)

    fun haySesionActiva(): Boolean {
        return usuarioActual != null || !tokenSesion.isNullOrBlank()
    }

    fun iniciarSesion(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Ingresa tu correo y contraseña"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val respuesta = AuthRepository.login(email.trim(), password)
                usuarioActual = respuesta.usuario ?: Usuario(email = email.trim())
                tokenSesion = respuesta.token
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "No se pudo iniciar sesión: ${e.localizedMessage ?: "Error de conexión"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun registrarUsuario(onSuccess: () -> Unit) {
        if (nombre.isBlank() || email.isBlank() || password.length < 6) {
            errorMessage = "Completa tu nombre, correo y una contraseña de mínimo 6 caracteres"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val respuesta = AuthRepository.registrar(nombre.trim(), email.trim(), password)
                usuarioActual = respuesta.usuario ?: Usuario(nombre = nombre.trim(), email = email.trim())
                tokenSesion = respuesta.token
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Error al registrar cuenta: ${e.localizedMessage ?: "Error de conexión"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
        tokenSesion = null
        password = ""
    }
}