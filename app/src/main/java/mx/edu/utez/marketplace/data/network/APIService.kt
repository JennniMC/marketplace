package mx.edu.utez.marketplace.data.network

import mx.edu.utez.marketplace.data.model.AuthResponse
import mx.edu.utez.marketplace.data.model.LoginRequest
import mx.edu.utez.marketplace.data.model.Producto
import mx.edu.utez.marketplace.data.model.Usuario
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface APIService {


    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro")
    suspend fun registrar(@Body usuario: Usuario): AuthResponse


    @GET("productos")
    suspend fun getProductos(): List<Producto>

    @GET("productos/{id}")
    suspend fun getProducto(@Path("id") id: Int): Producto

    @POST("productos")
    suspend fun createProducto(@Body producto: Producto): Producto

    @PUT("productos/{id}")
    suspend fun updateProducto(@Path("id") id: Int, @Body producto: Producto): Producto

    @DELETE("productos/{id}")
    suspend fun deleteProducto(@Path("id") id: Int): Boolean
}