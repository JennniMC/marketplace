package mx.edu.utez.marketplace.data.model

data class Usuario(
    var id: Int = 0,
    var nombre: String = "",
    var email: String = "",
    var password: String = "",
    var palabraSecreta: String = ""
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RecuperarRequest(
    val email: String,
    val palabraSecreta: String,
    val nuevaPassword: String
)

data class AuthResponse(
    val mensaje: String = "",
    val token: String = "",
    val usuario: Usuario? = null
)