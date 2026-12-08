package com.example.pizzeriaapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun InicioScreen(tablero: Tablero, navegar: (Int) -> Unit, actualizar: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 224.dp)
            .clip(MaterialTheme.shapes.large).background(Color(0xFF281710))
    ) {
        Image(
            painterResource(R.drawable.pizza_margarita), null,
            Modifier.matchParentSize(), contentScale = ContentScale.Crop, alignment = Alignment.Center
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(listOf(Color(0xFA19100C), Color(0xDE22150F), Color(0x50302010)))
            )
        )
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Tu pizzería, al día", color = Color(0xFFFFF2EA),
                style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() }
            )
            Text("Gestiona pedidos, clientes y despacho.", color = Color(0xFFF1DFD2))
            Spacer(Modifier.height(2.dp))
            Button(onClick = { navegar(1) }, contentPadding = PaddingValues(horizontal = 16.dp)) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("Nuevo pedido")
            }
        }
    }
    ResumenScreen(tablero, actualizar)
    Text("Gestión", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
    AccesoGestion("Listado de pedidos", Icons.Default.Receipt) { navegar(9) }
    AccesoGestion("Clientes", Icons.Default.People) { navegar(6) }
    AccesoGestion("Repartidores", Icons.Default.DeliveryDining) { navegar(10) }
}

@Composable
fun ResumenScreen(tablero: Tablero, actualizar: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Resumen de operaciones", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        IconButton(onClick = actualizar, enabled = !tablero.cargando) {
            Icon(Icons.Default.Refresh, "Actualizar resumen")
        }
    }
    AnimatedVisibility(tablero.cargando) { IndicadorCarga("Cargando operaciones…") }
    if (tablero.error != null) {
        Text(tablero.error, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = actualizar) { Text("Reintentar") }
    } else if (!tablero.cargando) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columnas = when {
                maxWidth >= 640.dp -> 4
                maxWidth >= 320.dp -> 2
                else -> 1
            }
            val indicadores = listOf(
                "Pedidos activos" to tablero.activos, "Entregados" to tablero.entregados,
                "Clientes" to tablero.clientes, "Ingredientes con stock bajo" to tablero.stockBajo
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                indicadores.chunked(columnas).forEach { fila ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        fila.forEach { (titulo, valor) -> Indicador(titulo, valor, Modifier.weight(1f)) }
                    }
                }
            }
        }
        Text(
            "Total de pedidos: ${tablero.pedidos} · Último cliente: ${tablero.ultimoCliente}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun Indicador(titulo: String, valor: Int, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.padding(13.dp)) {
            Text(valor.toString(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.secondary)
            Text(titulo, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AccesoGestion(titulo: String, icono: ImageVector, abrir: () -> Unit) {
    OutlinedCard(onClick = abrir, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        ListItem(
            headlineContent = { Text(titulo) },
            leadingContent = { Icon(icono, null, tint = MaterialTheme.colorScheme.primary) },
            trailingContent = { Icon(Icons.Default.ChevronRight, null) }
        )
    }
}
