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
    var palabraSecreta by mutableStateOf("")
    var nuevaPassword by mutableStateOf("")

    // 0 = Login, 1 = Registro, 2 = Recuperar contraseña
    var modoPantalla by mutableStateOf(0)

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)
    var successMessage by mutableStateOf<String?>(null)
    var usuarioActual by mutableStateOf<Usuario?>(null)
    var tokenSesion by mutableStateOf<String?>(null)

    fun haySesionActiva(): Boolean = usuarioActual != null || !tokenSesion.isNullOrBlank()

    fun iniciarSesion(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Ingresa tu correo y contraseña"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val resp = AuthRepository.login(email.trim(), password)
                usuarioActual = resp.usuario ?: Usuario(email = email.trim())
                tokenSesion = resp.token
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Correo o contraseña incorrectos"
            } finally {
                isLoading = false
            }
        }
    }

    fun registrarUsuario(onSuccess: () -> Unit) {
        if (nombre.isBlank() || email.isBlank() || password.length < 6 || palabraSecreta.isBlank()) {
            errorMessage = "Completa todos los campos (contraseña mín. 6 caracteres)"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val resp = AuthRepository.registrar(nombre.trim(), email.trim(), password, palabraSecreta.trim())
                usuarioActual = resp.usuario ?: Usuario(nombre = nombre.trim(), email = email.trim())
                tokenSesion = resp.token
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "No se pudo registrar (verifica si el correo ya existe)"
            } finally {
                isLoading = false
            }
        }
    }

    fun recuperarCuenta() {
        if (email.isBlank() || palabraSecreta.isBlank() || nuevaPassword.length < 6) {
            errorMessage = "Ingresa correo, palabra secreta y nueva clave (mín. 6 caracteres)"
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null
            try {
                AuthRepository.recuperar(email.trim(), palabraSecreta.trim(), nuevaPassword)
                successMessage = "¡Contraseña actualizada! Ya puedes iniciar sesión"
                password = ""
                nuevaPassword = ""
                palabraSecreta = ""
                modoPantalla = 0
            } catch (e: Exception) {
                errorMessage = "Correo o palabra secreta incorrectos"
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