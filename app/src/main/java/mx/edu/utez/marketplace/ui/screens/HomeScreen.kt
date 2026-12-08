package mx.edu.utez.marketplace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import mx.edu.utez.marketplace.data.model.Producto
import mx.edu.utez.marketplace.viewmodel.ProductoViewModel
import mx.edu.utez.marketplace.viewmodel.PuntoEntrega

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuarioActualId: Int,
    usuarioActualNombre: String,
    productoViewModel: ProductoViewModel,
    onNavegarPublicar: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    var tabSeleccionada by remember { mutableIntStateOf(0) } // 0 = Catálogo, 1 = Mis Compras, 2 = Panel Vendedor
    var productoAConfirmarCompra by remember { mutableStateOf<Producto?>(null) }

    productoAConfirmarCompra?.let { prod ->
        AlertDialog(
            onDismissRequest = { productoAConfirmarCompra = null },
            title = { Text("Confirmar compra") },
            text = {
                Text(
                    "¿Seguro que deseas apartar/comprar \"${prod.titulo}\" por $${"%.2f".format(prod.precio)} MXN?\n\nRecuerda que el pago se realiza únicamente en efectivo al momento de la entrega."
                )
            },
            confirmButton = {
                Button(onClick = {
                    productoViewModel.comprarProducto(prod.id, usuarioActualId, usuarioActualNombre)
                    productoAConfirmarCompra = null
                }) {
                    Text("Sí, confirmar compra")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoAConfirmarCompra = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    val estadosDisponibles = productoViewModel.obtenerEstadosDisponibles()

    val listaFiltrada = when (tabSeleccionada) {
        1 -> productoViewModel.productos.filter { it.compradorId == usuarioActualId && !it.disponible }
        2 -> productoViewModel.productos.filter { it.vendedorId == usuarioActualId || it.vendedorId == 0 }
        else -> {
            if (productoViewModel.estadoFiltroSeleccionado == "Todos") {
                productoViewModel.productos
            } else {
                productoViewModel.productos.filter { prod ->
                    productoViewModel.parsearPuntos(prod.puntosEntrega)
                        .any { it.estado.equals(productoViewModel.estadoFiltroSeleccionado, ignoreCase = true) }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Marketplace") },
                    actions = {
                        IconButton(onClick = { productoViewModel.cargarProductos() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                        }
                        IconButton(onClick = onCerrarSesion) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                        }
                    }
                )
                TabRow(selectedTabIndex = tabSeleccionada) {
                    Tab(selected = tabSeleccionada == 0, onClick = { tabSeleccionada = 0 }, text = { Text("Catálogo") })
                    Tab(selected = tabSeleccionada == 1, onClick = { tabSeleccionada = 1 }, text = { Text("Mis Compras") })
                    Tab(selected = tabSeleccionada == 2, onClick = { tabSeleccionada = 2 }, text = { Text("Panel Vendedor") })
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavegarPublicar) {
                Icon(Icons.Default.Add, contentDescription = "Publicar producto")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (tabSeleccionada == 0 && estadosDisponibles.size > 1) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(estadosDisponibles) { estado ->
                        FilterChip(
                            selected = productoViewModel.estadoFiltroSeleccionado == estado,
                            onClick = { productoViewModel.estadoFiltroSeleccionado = estado },
                            label = { Text(estado) }
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                if (productoViewModel.isLoading && productoViewModel.productos.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (listaFiltrada.isEmpty()) {
                    val mensajeVacio = when (tabSeleccionada) {
                        1 -> "Aún no has comprado ningún artículo."
                        2 -> "No tienes publicaciones aún. Toca + para crear una."
                        else -> "No hay productos en este estado todavía."
                    }
                    Text(text = mensajeVacio, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                color = Color(0xFFFEF3C7),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Pago únicamente en efectivo contra entrega en los puntos indicados",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF78350F),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        items(listaFiltrada) { producto ->
                            val puntos = productoViewModel.parsearPuntos(producto.puntosEntrega)
                            val imagenBitmap = remember(producto.imagenUrl) {
                                productoViewModel.decodificarImagenBase64(producto.imagenUrl)
                            }
                            ProductoCard(
                                producto = producto,
                                imagenBitmap = imagenBitmap,
                                puntos = puntos,
                                modoTab = tabSeleccionada,
                                esMio = producto.vendedorId == usuarioActualId,
                                onSolicitarCompra = { productoAConfirmarCompra = producto },
                                onConfirmarRecibido = { productoViewModel.confirmarEntregaORecepcion(producto.id, "comprador") },
                                onConfirmarEntregado = { productoViewModel.confirmarEntregaORecepcion(producto.id, "vendedor") },
                                onCancelarCompra = { productoViewModel.cambiarDisponibilidad(producto.id, true) },
                                onAlternarEstado = { productoViewModel.cambiarDisponibilidad(producto.id, !producto.disponible) },
                                onEliminar = { productoViewModel.eliminarProducto(producto.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductoCard(
    producto: Producto,
    imagenBitmap: ImageBitmap?,
    puntos: List<PuntoEntrega>,
    modoTab: Int,
    esMio: Boolean,
    onSolicitarCompra: () -> Unit,
    onConfirmarRecibido: () -> Unit,
    onConfirmarEntregado: () -> Unit,
    onCancelarCompra: () -> Unit,
    onAlternarEstado: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (imagenBitmap != null) {
                Image(
                    bitmap = imagenBitmap,
                    contentDescription = producto.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = producto.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (producto.disponible) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (producto.disponible) "Disponible" else "Vendido",
                        color = if (producto.disponible) Color(0xFF166534) else Color(0xFF991B1B),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$%.2f MXN (Solo efectivo)".format(producto.precio),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            if (producto.descripcion.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = producto.descripcion, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "Contacto vendedor: ${producto.telefono}", style = MaterialTheme.typography.bodySmall)

            // Mostrar quién pidió la compra cuando ya está apartado/vendido
            if (!producto.disponible && producto.compradorNombre.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = Color(0xFFE0E7FF),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Apartado / Comprado por: ${producto.compradorNombre}",
                        color = Color(0xFF1E3A8A),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Puntos de entrega disponibles:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            if (puntos.isNotEmpty()) {
                puntos.forEach { punto ->
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "${punto.estado} - ${punto.direccion}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Coordenadas: %.4f, %.4f".format(punto.lat, punto.lng),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (modoTab) {
                1 -> { // Mis Compras (Comprador)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onConfirmarRecibido,
                            enabled = !producto.recibidoComprador,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (producto.recibidoComprador)
                                    "Recibido confirmado (esperando al vendedor)"
                                else
                                    "Confirmar producto recibido"
                            )
                        }
                        if (!producto.recibidoComprador) {
                            OutlinedButton(onClick = onCancelarCompra, modifier = Modifier.fillMaxWidth()) {
                                Text("Cancelar compra")
                            }
                        }
                    }
                }
                2 -> { // Panel Vendedor (Dueño)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!producto.disponible) {
                            Button(
                                onClick = onConfirmarEntregado,
                                enabled = !producto.entregadoVendedor,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (producto.entregadoVendedor)
                                        "Entregado confirmado (esperando al comprador)"
                                    else
                                        "Marcar como entregado"
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(onClick = onAlternarEstado, modifier = Modifier.weight(1f)) {
                                Text(if (producto.disponible) "Marcar vendido" else "Reactivar")
                            }
                            IconButton(onClick = onEliminar) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                else -> { // Catálogo
                    if (producto.disponible && !esMio) {
                        Button(onClick = onSolicitarCompra, modifier = Modifier.fillMaxWidth()) {
                            Text("Comprar en efectivo")
                        }
                    }
                }
            }
        }
    }
}