@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.pizzeriaapp

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.domain.EstadoPedido

class PedidosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PizzeriaApplication
        val destacado = intent.getIntExtra(EXTRA_PEDIDO, -1).takeIf { it > 0 }
        setContent {
            ConTema(app) {
                val pedidos: PedidosViewModel = viewModel(factory = app.factory)
                val ui by pedidos.ui.collectAsStateWithLifecycle()
                PedidosScreen(
                    ui, destacado, ::finish, pedidos::avanzar, pedidos::cancelar,
                    { compartir(intentCompartirPedido(it)) }, { compartir(intentExportarPedidos()) },
                    pedidos::consumirMensaje
                )
            }
        }
    }

    private fun compartir(intent: Intent) {
        try {
            startActivity(Intent.createChooser(intent, "Compartir pedidos"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No hay una aplicación disponible para compartir.", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_PEDIDO = "com.example.pizzeriaapp.extra.PEDIDO"
    }
}

internal fun intentCompartirPedido(pedido: PedidoFila): Intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, "Pedido #${pedido.numero}")
    putExtra(Intent.EXTRA_TEXT, pedido.resumen)
}

internal fun intentExportarPedidos(): Intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/csv"
    putExtra(Intent.EXTRA_STREAM, PedidosProvider.CSV_URI)
    clipData = ClipData.newRawUri("pedidos.csv", PedidosProvider.CSV_URI)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
}

@Composable
private fun PedidosScreen(
    ui: OperacionUi,
    destacadoInicial: Int?,
    volver: () -> Unit,
    avanzar: (Int, EstadoPedido) -> Unit,
    cancelar: (Int, EstadoPedido) -> Unit,
    compartir: (PedidoFila) -> Unit,
    exportar: () -> Unit,
    consumir: () -> Unit
) {
    var destacado by rememberSaveable { mutableStateOf(destacadoInicial) }
    var filtro by rememberSaveable { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    var confirmarCancelacion by rememberSaveable { mutableStateOf<Int?>(null) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(ui.mensaje) {
        if (ui.mensaje != null) {
            snackbar.showSnackbar(ui.mensaje)
            consumir()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(destacado?.let { "Pedido #$it" } ?: "Pedidos") },
                navigationIcon = { BotonVolver(volver) },
                actions = {
                    IconButton(onClick = exportar) {
                        Icon(Icons.Default.FileDownload, "Exportar pedidos a CSV")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = androidx.compose.ui.Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 850.dp).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    if (destacado != null) TextButton(onClick = { destacado = null }) { Text("Ver todos los pedidos") }
                    else Box {
                        OutlinedButton(onClick = { menu = true }) {
                            Text("Estado: ${EstadoPedido.entries.firstOrNull { it.name == filtro }?.etiqueta ?: "Todos"}")
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Todos") }, onClick = { filtro = null; menu = false })
                            EstadoPedido.entries.forEach { estado ->
                                DropdownMenuItem(
                                    text = { Text(estado.etiqueta) },
                                    onClick = { filtro = estado.name; menu = false }
                                )
                            }
                        }
                    }
                }
                val visibles = ui.pedidos.filter {
                    if (destacado != null) it.numero == destacado else filtro == null || it.estado.name == filtro
                }
                if (visibles.isEmpty()) item {
                    Text(
                        when {
                            destacado != null -> "El pedido solicitado no está disponible en este dispositivo."
                            filtro != null -> "No hay pedidos con este estado."
                            else -> "Aún no hay pedidos registrados. Crea uno desde Inicio."
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(visibles, key = { it.numero }) { pedido ->
                    PedidoCard(
                        pedido, destacado != null,
                        { avanzar(pedido.numero, pedido.estado) }, { confirmarCancelacion = pedido.numero }
                    ) {
                        compartir(pedido)
                    }
                }
            }
        }
    }

    ui.pedidos.firstOrNull { it.numero == confirmarCancelacion }?.let { pedido ->
        AlertDialog(
            onDismissRequest = { confirmarCancelacion = null },
            title = { Text("Cancelar pedido #${pedido.numero}") },
            text = {
                Text(if (pedido.estado == EstadoPedido.EN_PREPARACION) {
                    "Los ingredientes reservados volverán al inventario."
                } else {
                    "El pedido ya fue preparado. Su consumo se mantiene en el inventario."
                })
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarCancelacion = null
                    cancelar(pedido.numero, pedido.estado)
                }) { Text("Confirmar cancelación") }
            },
            dismissButton = { TextButton(onClick = { confirmarCancelacion = null }) { Text("Volver") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PedidoCard(
    pedido: PedidoFila, detalle: Boolean, avanzar: () -> Unit, cancelar: () -> Unit, compartir: () -> Unit
) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("#${pedido.numero} · ${pedido.cliente}", style = MaterialTheme.typography.titleLarge)
            Text(pedido.fecha, style = MaterialTheme.typography.bodySmall)
            EstadoEtiqueta(pedido.estado)
            Text(pedido.productos, color = MaterialTheme.colorScheme.onSurfaceVariant)
            pedido.repartidor?.let { Text("Repartidor: $it") }
            if (detalle) pedido.notas?.let { Text("Observaciones: $it") }
            Text(formatoPesos(pedido.total), style = MaterialTheme.typography.titleMedium)
            val accion = when (pedido.estado) {
                EstadoPedido.EN_PREPARACION -> "Marcar como listo"
                EstadoPedido.LISTO -> "Asignar repartidor"
                EstadoPedido.EN_CAMINO -> "Marcar entregado"
                EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO -> null
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (accion != null) Button(onClick = avanzar) { Text(accion) }
                if (pedido.estado == EstadoPedido.EN_PREPARACION || pedido.estado == EstadoPedido.LISTO) {
                    OutlinedButton(onClick = cancelar) { Text("Cancelar") }
                }
                TextButton(onClick = compartir) {
                    Icon(Icons.Default.Share, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Compartir")
                }
            }
        }
    }
}

@Composable
private fun EstadoEtiqueta(estado: EstadoPedido) {
    val tema = MaterialTheme.colorScheme
    val (fondo, texto) = when (estado) {
        EstadoPedido.EN_PREPARACION -> tema.primaryContainer to tema.onPrimaryContainer
        EstadoPedido.LISTO -> tema.secondaryContainer to tema.onSecondaryContainer
        EstadoPedido.EN_CAMINO -> tema.surfaceVariant to tema.onSurfaceVariant
        EstadoPedido.ENTREGADO -> tema.tertiaryContainer to tema.onTertiaryContainer
        EstadoPedido.CANCELADO -> tema.errorContainer to tema.onErrorContainer
    }
    Surface(color = fondo, contentColor = texto, shape = MaterialTheme.shapes.small) {
        Text(estado.etiqueta, Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelLarge)
    }
}
