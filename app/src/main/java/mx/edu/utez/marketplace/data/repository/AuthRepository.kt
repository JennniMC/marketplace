package mx.edu.utez.marketplace.data.repository

import mx.edu.utez.marketplace.data.model.AuthResponse
import mx.edu.utez.marketplace.data.model.LoginRequest
import mx.edu.utez.marketplace.data.model.Usuario
import mx.edu.utez.marketplace.data.network.RetrofitClient

object AuthRepository {
    private val api = RetrofitClient.apiService

    suspend fun login(email: String, password: String): AuthResponse {
        return api.login(LoginRequest(email = email, password = password))
    }

    suspend fun registrar(nombre: String, email: String, password: String): AuthResponse {
        return api.registrar(Usuario(nombre = nombre, email = email, password = password))
    }
}