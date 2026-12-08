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

    val ubicacionDefault = LatLng(18.9242, -99.2216)

    var ubicacionSeleccionada by mutableStateOf(ubicacionDefault)
    var tienePermisoUbicacion by mutableStateOf(false)
    var mensajeEstado by mutableStateOf("Toca cualquier punto del mapa para fijar la entrega")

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
                }
            }
    }
}