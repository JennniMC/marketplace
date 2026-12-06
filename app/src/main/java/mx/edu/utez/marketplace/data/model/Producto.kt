package mx.edu.utez.marketplace.data.model

data class Producto(
    var id: String = "",
    var titulo: String = "",
    var precio: Double = 0.0,
    var descripcion: String = "",
    var telefono: String = "",
    var imagenUrl: String = "",
    var latitud: Double = 0.0,
    var longitud: Double = 0.0
)