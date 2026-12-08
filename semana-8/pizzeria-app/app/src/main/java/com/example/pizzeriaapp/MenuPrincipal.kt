package com.example.pizzeriaapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

private data class Acceso(val nombre: String, val icono: ImageVector, val destino: Int)

private val Accesos = listOf(
    Acceso("Inicio", Icons.Default.Home, 0),
    Acceso("Pedidos", Icons.Default.Receipt, 9),
    Acceso("Catálogo", Icons.Default.LocalPizza, 7),
    Acceso("Inventario", Icons.Default.Inventory2, 5)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPrincipal(
    oscuro: Boolean,
    alternarTema: () -> Unit,
    notificaciones: () -> Unit,
    navegar: (Int) -> Unit
) {
    var menu by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painterResource(R.drawable.logo_pizzeria), null, Modifier.size(36.dp))
                Text("PizzaApp")
            }
        },
        actions = {
            IconButton(onClick = alternarTema) {
                val icono = if (oscuro) Icons.Default.LightMode else Icons.Default.DarkMode
                Icon(icono, if (oscuro) "Activar tema claro" else "Activar tema oscuro")
            }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "Más opciones") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    listOf(
                        Acceso("Clientes", Icons.Default.People, 6),
                        Acceso("Repartidores", Icons.Default.DeliveryDining, 10),
                        Acceso("Resumen general", Icons.Default.Assessment, 8)
                    ).forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion.nombre) },
                            leadingIcon = { Icon(opcion.icono, null) },
                            onClick = { menu = false; navegar(opcion.destino) }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Notificaciones") },
                        leadingIcon = { Icon(Icons.Default.Notifications, null) },
                        onClick = { menu = false; notificaciones() }
                    )
                }
            }
        }
    )
}

@Composable
fun BarraSecciones(destino: Int, navegar: (Int) -> Unit) {
    NavigationBar {
        Accesos.forEach {
            NavigationBarItem(
                selected = destino == it.destino,
                onClick = { navegar(it.destino) },
                icon = { Icon(it.icono, null) },
                label = { Text(it.nombre) }
            )
        }
    }
}

@Composable
fun RailSecciones(destino: Int, navegar: (Int) -> Unit) {
    NavigationRail {
        Accesos.forEach {
            NavigationRailItem(
                selected = destino == it.destino,
                onClick = { navegar(it.destino) },
                icon = { Icon(it.icono, null) },
                label = { Text(it.nombre) }
            )
        }
    }
}
