package com.example.pizzeriaapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.domain.Producto
import com.example.pizzeriaapp.domain.esPromocionable

@Composable
fun ProductosScreen(catalogo: List<Producto>, volver: () -> Unit, registrar: () -> Unit) {
    Encabezado("Catálogo", volver)
    if (catalogo.isEmpty()) Text("El catálogo está vacío.")
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columnas = if (maxWidth >= 720.dp) 3 else if (maxWidth >= 490.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            catalogo.chunked(columnas).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    fila.forEach { PizzaCard(it, Modifier.weight(1f)) }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    Button(onClick = registrar, modifier = Modifier.fillMaxWidth()) { Text("Registrar pedido") }
}

@Composable
private fun PizzaCard(pizza: Producto, modifier: Modifier) {
    val foto = when (pizza.nombre) {
        "Margarita" -> R.drawable.pizza_margarita
        "Pepperoni" -> R.drawable.pizza_pepperoni
        "Vegetariana" -> R.drawable.pizza_vegetariana
        else -> null
    }
    ElevatedCard(modifier) {
        if (foto != null) {
            Image(painterResource(foto), null, Modifier.fillMaxWidth().height(165.dp), contentScale = ContentScale.Crop)
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(pizza.nombre, style = MaterialTheme.typography.titleLarge)
            Text(formatoPesos(pizza.precio), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            Text(pizza.ingredientes.keys.joinToString(" · "), color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (esPromocionable(pizza)) {
                Text("Elegible para promoción de temporada", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
