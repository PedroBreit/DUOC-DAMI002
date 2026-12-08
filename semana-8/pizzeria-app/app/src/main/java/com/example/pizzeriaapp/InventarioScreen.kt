package com.example.pizzeriaapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun PantallaInventario(
    e: RegistroEstado,
    cantidad: (String, String) -> Unit,
    reponer: (String) -> Unit,
    volver: () -> Unit
) {
    Encabezado("Inventario", volver)
    Text("Existencias y reposición", color = MaterialTheme.colorScheme.onSurfaceVariant)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnas = if (maxWidth >= 650.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            e.stock.entries.chunked(columnas).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    fila.forEach { (ingrediente, actual) ->
                        StockCard(
                            ingrediente, actual, e.cantidades[ingrediente].orEmpty(),
                            e.reposicionValida[ingrediente] == true, { cantidad(ingrediente, it) },
                            { reponer(ingrediente) }, Modifier.weight(1f)
                        )
                    }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun StockCard(
    ingrediente: String,
    actual: Int,
    entrada: String,
    valida: Boolean,
    cantidad: (String) -> Unit,
    reponer: () -> Unit,
    modifier: Modifier
) {
    OutlinedCard(modifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(ingrediente, style = MaterialTheme.typography.titleLarge)
            Text("$actual unidades", style = MaterialTheme.typography.titleMedium)
            if (actual <= UMBRAL_STOCK) {
                val color = MaterialTheme.colorScheme.error
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, Modifier.size(18.dp), tint = color)
                    Text(if (actual == 0) "Agotado" else "Stock bajo", color = color)
                }
            }
            OutlinedTextField(
                value = entrada, onValueChange = cantidad, label = { Text("Unidades de $ingrediente") },
                singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), isError = entrada.isNotEmpty() && !valida,
                supportingText = if (entrada.isNotEmpty() && !valida) {
                    { Text("Ingresa entre 1 y 10.000 unidades") }
                } else null
            )
            Button(onClick = reponer, enabled = valida) { Text("Reponer") }
        }
    }
}
