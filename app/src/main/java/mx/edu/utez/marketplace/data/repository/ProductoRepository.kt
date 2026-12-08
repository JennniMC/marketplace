package mx.edu.utez.marketplace.data.repository

import mx.edu.utez.marketplace.data.model.Producto
import mx.edu.utez.marketplace.data.network.RetrofitClient

object ProductoRepository {
    private val api = RetrofitClient.apiService

    suspend fun obtenerProductos(): List<Producto> = api.getProductos()

    suspend fun crearProducto(producto: Producto): Producto = api.createProducto(producto)

    suspend fun comprarProducto(productoId: Int, compradorId: Int, compradorNombre: String) =
        api.comprarProducto(
            productoId,
            mapOf("compradorId" to compradorId.toString(), "compradorNombre" to compradorNombre)
        )

    suspend fun confirmarEntrega(productoId: Int, rol: String) =
        api.confirmarEntrega(productoId, mapOf("rol" to rol))

    suspend fun cambiarDisponibilidad(productoId: Int, disponible: Boolean) =
        api.cambiarEstadoProducto(productoId, mapOf("disponible" to disponible))

    suspend fun eliminarProducto(id: Int): Boolean = api.deleteProducto(id)
}