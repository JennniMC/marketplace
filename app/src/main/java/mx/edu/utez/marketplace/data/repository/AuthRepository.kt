package mx.edu.utez.marketplace.data.repository

import mx.edu.utez.marketplace.data.model.AuthResponse
import mx.edu.utez.marketplace.data.model.LoginRequest
import mx.edu.utez.marketplace.data.model.RecuperarRequest
import mx.edu.utez.marketplace.data.model.Usuario
import mx.edu.utez.marketplace.data.network.RetrofitClient

object AuthRepository {
    private val api = RetrofitClient.apiService

    suspend fun login(email: String, password: String): AuthResponse =
        api.login(LoginRequest(email = email, password = password))

    suspend fun registrar(nombre: String, email: String, password: String, palabraSecreta: String): AuthResponse =
        api.registrar(Usuario(nombre = nombre, email = email, password = password, palabraSecreta = palabraSecreta))

    suspend fun recuperar(email: String, palabraSecreta: String, nuevaPassword: String): AuthResponse =
        api.recuperarPassword(RecuperarRequest(email, palabraSecreta, nuevaPassword))
}