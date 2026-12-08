package mx.edu.utez.marketplace.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import mx.edu.utez.marketplace.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicarProductoScreen(
    vendedorId: Int,
    productoViewModel: ProductoViewModel,
    onAbrirMapa: () -> Unit,
    onProductoPublicado: () -> Unit,
    onCancelar: () -> Unit
) {
    val context = LocalContext.current

    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            productoViewModel.procesarImagenGaleria(context, uri)
        }
    }

    if (productoViewModel.coordenadaPendiente != null) {
        var estadoTexto by remember { mutableStateOf("") }
        var direccionTexto by remember { mutableStateOf("") }
        var errorDialogo by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { productoViewModel.coordenadaPendiente = null },
            title = { Text("Detalles del punto de entrega") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Escribe la ubicación legible para que el comprador sepa dónde verse:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = estadoTexto,
                        onValueChange = { estadoTexto = it },
                        label = { Text("Estado (ej. Morelos, CDMX) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = direccionTexto,
                        onValueChange = { direccionTexto = it },
                        label = { Text("Calle, colonia o referencia *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorDialogo?.let {
                        Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (estadoTexto.isBlank() || direccionTexto.isBlank()) {
                        errorDialogo = "Completa estado y calle/referencia"
                    } else {
                        productoViewModel.confirmarPuntoConDireccion(estadoTexto, direccionTexto)
                    }
                }) {
                    Text("Guardar punto")
                }
            },
            dismissButton = {
                TextButton(onClick = { productoViewModel.coordenadaPendiente = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publicar producto") },
                navigationIcon = {
                    IconButton(onClick = onCancelar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFFB45309))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Aviso: Todas las ventas son pago contra entrega únicamente en efectivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF78350F),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            OutlinedTextField(
                value = productoViewModel.formTitulo,
                onValueChange = { productoViewModel.formTitulo = it },
                label = { Text("Título del producto *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = productoViewModel.formPrecio,
                onValueChange = { productoViewModel.formPrecio = it },
                label = { Text("Precio en efectivo (MXN) *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = productoViewModel.formDescripcion,
                onValueChange = { productoViewModel.formDescripcion = it },
                label = { Text("Descripción") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = productoViewModel.formTelefono,
                onValueChange = { productoViewModel.formTelefono = it },
                label = { Text("Teléfono / WhatsApp *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { galeriaLauncher.launch("image/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (productoViewModel.formImagenData.isNotBlank())
                        "Cambiar foto seleccionada de galería"
                    else
                        "Subir foto desde mi galería"
                )
            }

            val previewBitmap = remember(productoViewModel.formImagenData) {
                productoViewModel.decodificarImagenBase64(productoViewModel.formImagenData)
            }
            if (previewBitmap != null) {
                Image(
                    bitmap = previewBitmap,
                    contentDescription = "Vista previa",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }

            Text(
                text = "Puntos de entrega (${productoViewModel.formPuntosEntrega.size}/3):",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            productoViewModel.formPuntosEntrega.forEachIndexed { index, punto ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Estado: ${punto.estado}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(text = punto.direccion, style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "GPS: %.4f, %.4f".format(punto.lat, punto.lng),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { productoViewModel.eliminarPuntoEntrega(index) }) {
                            Icon(Icons.Default.Close, contentDescription = "Quitar punto")
                        }
                    }
                }
            }

            if (productoViewModel.formPuntosEntrega.size < 3) {
                OutlinedButton(
                    onClick = onAbrirMapa,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Agregar punto en mapa (${productoViewModel.formPuntosEntrega.size}/3)")
                }
            }

            productoViewModel.errorMessage?.let { error ->
                Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (productoViewModel.isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { productoViewModel.publicarProducto(vendedorId, onProductoPublicado) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Guardar y publicar")
                }
            }
        }
    }
}