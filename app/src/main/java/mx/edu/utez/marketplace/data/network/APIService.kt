package mx.edu.utez.marketplace.data.network

import mx.edu.utez.marketplace.data.model.*
import retrofit2.http.*

interface APIService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro")
    suspend fun registrar(@Body usuario: Usuario): AuthResponse

    @POST("auth/recuperar")
    suspend fun recuperarPassword(@Body request: RecuperarRequest): AuthResponse

    @GET("productos")
    suspend fun getProductos(): List<Producto>

    @POST("productos")
    suspend fun createProducto(@Body producto: Producto): Producto

    @PUT("productos/{id}/comprar")
    suspend fun comprarProducto(@Path("id") id: Int, @Body body: Map<String, String>): AuthResponse

    @PUT("productos/{id}/confirmar-entrega")
    suspend fun confirmarEntrega(@Path("id") id: Int, @Body body: Map<String, String>): AuthResponse

    @PUT("productos/{id}/estado")
    suspend fun cambiarEstadoProducto(@Path("id") id: Int, @Body body: Map<String, Boolean>): AuthResponse

    @DELETE("productos/{id}")
    suspend fun deleteProducto(@Path("id") id: Int): Boolean
}