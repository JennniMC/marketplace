package mx.edu.utez.marketplace.data.model

data class Producto(
    var id: Int = 0,
    var titulo: String = "",
    var precio: Double = 0.0,
    var descripcion: String = "",
    var telefono: String = "",
    var imagenUrl: String = "",
    var latitud: Double = 0.0,
    var longitud: Double = 0.0,
    var puntosEntrega: String = "[]",
    var disponible: Boolean = true,
    var vendedorId: Int = 0,
    var compradorId: Int = 0,
    var compradorNombre: String = "",
    var entregadoVendedor: Boolean = false,
    var recibidoComprador: Boolean = false
)