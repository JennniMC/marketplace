package mx.edu.utez.marketplace.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng

class MapaViewModel : ViewModel() {

    // Coordenadas por defecto: UTEZ (Emiliano Zapata, Morelos)
    val ubicacionDefault = LatLng(18.8504, -99.2007)

    var ubicacionSeleccionada by mutableStateOf(ubicacionDefault)
    var tienePermisoUbicacion by mutableStateOf(false)
    var mensajeEstado by mutableStateOf("Toca el mapa para fijar el punto de entrega")

    fun actualizarUbicacion(nuevaUbicacion: LatLng) {
        ubicacionSeleccionada = nuevaUbicacion
        mensajeEstado = "Punto fijado: %.4f, %.4f".format(
            nuevaUbicacion.latitude,
            nuevaUbicacion.longitude
        )
    }

    @SuppressLint("MissingPermission")
    fun obtenerUbicacionActual(context: Context, onUbicacionObtenida: (LatLng) -> Unit) {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    val actual = LatLng(location.latitude, location.longitude)
                    actualizarUbicacion(actual)
                    onUbicacionObtenida(actual)
                } else {
                    mensajeEstado = "No se pudo obtener GPS; usa el mapa manualmente"
                }
            }
            .addOnFailureListener {
                mensajeEstado = "Error al leer GPS; selecciona un punto en el mapa"
            }
    }
}