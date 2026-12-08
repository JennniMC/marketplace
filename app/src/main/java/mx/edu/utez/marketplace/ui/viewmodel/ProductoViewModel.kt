package mx.edu.utez.marketplace.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.launch
import mx.edu.utez.marketplace.data.model.Producto
import mx.edu.utez.marketplace.data.repository.ProductoRepository
import java.io.ByteArrayOutputStream

data class PuntoEntrega(
    val estado: String = "",
    val direccion: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

class ProductoViewModel : ViewModel() {

    private val gson = Gson()

    var productos by mutableStateOf<List<Producto>>(emptyList())
    var estadoFiltroSeleccionado by mutableStateOf("Todos")
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    var formTitulo by mutableStateOf("")
    var formPrecio by mutableStateOf("")
    var formDescripcion by mutableStateOf("")
    var formTelefono by mutableStateOf("")
    var formImagenData by mutableStateOf("")
    var formPuntosEntrega by mutableStateOf<List<PuntoEntrega>>(emptyList())
    var coordenadaPendiente by mutableStateOf<LatLng?>(null)

    init {
        cargarProductos()
    }

    fun procesarImagenGaleria(context: Context, uri: Uri) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val original = BitmapFactory.decodeStream(inputStream) ?: return
            val maxDim = 500
            val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val width = (original.width * ratio).toInt()
            val height = (original.height * ratio).toInt()
            val escalada = Bitmap.createScaledBitmap(original, width, height, true)

            val outputStream = ByteArrayOutputStream()
            escalada.compress(Bitmap.CompressFormat.JPEG, 65, outputStream)
            val bytes = outputStream.toByteArray()
            val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            formImagenData = "data:image/jpeg;base64,$base64"
        } catch (e: Exception) {
            errorMessage = "No se pudo cargar la foto de la galería"
        }
    }

    // Decodifica Base64 a ImageBitmap nativo para que siempre renderice sin depender de URLs externas
    fun decodificarImagenBase64(imagenData: String): ImageBitmap? {
        if (imagenData.isBlank()) return null
        return try {
            val limpio = imagenData.substringAfter("base64,", imagenData)
            val bytes = Base64.decode(limpio, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            bitmap?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    fun confirmarPuntoConDireccion(estado: String, direccion: String) {
        val coords = coordenadaPendiente ?: return
        if (formPuntosEntrega.size >= 3) return
        val nuevo = PuntoEntrega(
            estado = estado.trim(),
            direccion = direccion.trim(),
            lat = coords.latitude,
            lng = coords.longitude
        )
        formPuntosEntrega = formPuntosEntrega + nuevo
        coordenadaPendiente = null
    }

    fun eliminarPuntoEntrega(index: Int) {
        formPuntosEntrega = formPuntosEntrega.filterIndexed { i, _ -> i != index }
    }

    fun parsearPuntos(json: String): List<PuntoEntrega> {
        return try {
            val type = object : TypeToken<List<PuntoEntrega>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun obtenerEstadosDisponibles(): List<String> {
        val estados = productos.flatMap { parsearPuntos(it.puntosEntrega) }
            .map { it.estado.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
        return listOf("Todos") + estados
    }

    fun limpiarFormulario() {
        formTitulo = ""
        formPrecio = ""
        formDescripcion = ""
        formTelefono = ""
        formImagenData = ""
        formPuntosEntrega = emptyList()
        coordenadaPendiente = null
        errorMessage = null
    }

    fun cargarProductos() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                productos = ProductoRepository.obtenerProductos()
            } catch (e: Exception) {
                errorMessage = "Error al cargar catálogo: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun publicarProducto(vendedorId: Int, onSuccess: () -> Unit) {
        val precio = formPrecio.toDoubleOrNull()
        if (formTitulo.isBlank() || precio == null || precio <= 0 || formTelefono.isBlank()) {
            errorMessage = "Completa título, precio válido y teléfono"
            return
        }
        if (formPuntosEntrega.isEmpty()) {
            errorMessage = "Agrega al menos 1 punto de entrega con su dirección"
            return
        }

        val principal = formPuntosEntrega.first()
        val puntosJson = gson.toJson(formPuntosEntrega)

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val nuevo = Producto(
                    titulo = formTitulo.trim(),
                    precio = precio,
                    descripcion = formDescripcion.trim(),
                    telefono = formTelefono.trim(),
                    imagenUrl = formImagenData.trim(),
                    latitud = principal.lat,
                    longitud = principal.lng,
                    puntosEntrega = puntosJson,
                    disponible = true,
                    vendedorId = vendedorId
                )
                ProductoRepository.crearProducto(nuevo)
                limpiarFormulario()
                cargarProductos()
                onSuccess()
            } catch (e: Exception) {
                errorMessage = "Error al publicar: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun comprarProducto(productoId: Int, compradorId: Int, compradorNombre: String) {
        viewModelScope.launch {
            try {
                ProductoRepository.comprarProducto(productoId, compradorId, compradorNombre)
                cargarProductos()
            } catch (e: Exception) {
                errorMessage = "No se pudo completar la compra"
            }
        }
    }

    fun confirmarEntregaORecepcion(productoId: Int, rol: String) {
        viewModelScope.launch {
            try {
                ProductoRepository.confirmarEntrega(productoId, rol)
                cargarProductos()
            } catch (e: Exception) {
                errorMessage = "Error al confirmar entrega"
            }
        }
    }

    fun cambiarDisponibilidad(productoId: Int, disponible: Boolean) {
        viewModelScope.launch {
            try {
                ProductoRepository.cambiarDisponibilidad(productoId, disponible)
                cargarProductos()
            } catch (e: Exception) {
                errorMessage = "Error al actualizar disponibilidad"
            }
        }
    }

    fun eliminarProducto(id: Int) {
        viewModelScope.launch {
            try {
                ProductoRepository.eliminarProducto(id)
                cargarProductos()
            } catch (e: Exception) {
                errorMessage = "No se pudo eliminar"
            }
        }
    }
}