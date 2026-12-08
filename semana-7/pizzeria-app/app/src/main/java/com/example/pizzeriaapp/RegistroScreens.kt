package com.example.pizzeriaapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.domain.*
import com.example.pizzeriaapp.ui.theme.*

@Composable
fun SeleccionScreen(e: RegistroEstado, agregar: (Producto) -> Unit, quitar: (Producto) -> Unit, volver: () -> Unit, continuar: () -> Unit) {
    Encabezado("Seleccionar pizzas", volver)
    e.seleccion.forEach { item ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SuperficieOscura)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(item.producto.nombre, color = TextoPrincipal); Text(formatoPesos(item.producto.precio), color = TextoPrincipal) }
                Text(item.producto.ingredientes.keys.joinToString(", "), color = TextoSecundario)
                if (item.faltantes.isNotEmpty()) Text("Sin stock: " + item.faltantes.entries.joinToString { "${it.key} (${it.value})" }, color = ColorError)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = { quitar(item.producto) }, enabled = item.cantidad > 0) { Text("−") }
                    Text("${item.cantidad}", Modifier.padding(horizontal = 14.dp), color = TextoPrincipal)
                    Button(onClick = { agregar(item.producto) }, enabled = item.puedeAgregar) { Text("+") }
                }
            }
        }
    }
    Text("Pizzas: ${e.carrito.size} · Subtotal: ${formatoPesos(e.totales.subtotal)}", color = TextoPrincipal)
    Button(onClick = continuar, enabled = e.puedeContinuar, modifier = Modifier.fillMaxWidth()) { Text("Continuar") }
}

@Composable
fun ClientesScreen(e: RegistroEstado, clientes: List<Cliente>, seleccion: Boolean, elegir: (Cliente) -> Unit, abrir: () -> Unit, cerrar: () -> Unit, nombre: (String) -> Unit, telefono: (String) -> Unit, correo: (String) -> Unit, guardar: () -> Unit, volver: () -> Unit, continuar: () -> Unit) {
    Encabezado(if (seleccion) "Seleccionar cliente" else "Gestión de clientes", volver)
    clientes.forEach { c ->
        Card(Modifier.fillMaxWidth().clickable(enabled = seleccion) { elegir(c) }, colors = CardDefaults.cardColors(containerColor = SuperficieOscura)) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (seleccion) RadioButton(selected = e.cliente == c, onClick = { elegir(c) })
                Column { Text(c.nombre, color = TextoPrincipal); Text(c.correo, color = TextoSecundario) }
            }
        }
    }
    OutlinedButton(onClick = abrir, modifier = Modifier.fillMaxWidth()) { Text("+ Agregar cliente") }
    if (seleccion) Button(onClick = continuar, enabled = e.cliente != null, modifier = Modifier.fillMaxWidth()) { Text("Continuar al resumen") }
    if (e.formulario) AlertDialog(onDismissRequest = cerrar, containerColor = SuperficieOscura,
        title = { Text("Nuevo cliente", color = TextoPrincipal) },
        text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = e.nombre, onValueChange = nombre, label = { Text("Nombre completo") }, singleLine = true)
            OutlinedTextField(value = e.telefono, onValueChange = telefono, label = { Text("Teléfono") }, placeholder = { Text("+56 (912) 345-6789") }, singleLine = true)
            OutlinedTextField(value = e.correo, onValueChange = correo, label = { Text("Correo electrónico") }, singleLine = true)
            if (e.errorFormulario.isNotBlank()) Text(e.errorFormulario, color = ColorError)
        } }, confirmButton = { Button(onClick = guardar) { Text("Guardar cliente") } }, dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } })
}

@Composable
fun ConfirmacionScreen(e: RegistroEstado, volver: () -> Unit, confirmar: () -> Unit) {
    Encabezado("Resumen del pedido", volver)
    Text("Cliente: ${e.cliente?.nombre.orEmpty()}", color = TextoPrincipal)
    Text("Fecha: ${e.fecha}", color = TextoPrincipal)
    HorizontalDivider()
    e.detalle.forEach { Text(it, color = TextoPrincipal) }
    HorizontalDivider()
    Text("Subtotal: ${formatoPesos(e.totales.subtotal)}", color = TextoPrincipal)
    Text("Descuentos: ${formatoPesos(e.totales.descuento)}", color = TextoPrincipal)
    Text("IVA (19%): ${formatoPesos(e.totales.impuestos)}", color = TextoPrincipal)
    Text("Total final: ${formatoPesos(e.totales.total)}", color = TextoPrincipal, style = MaterialTheme.typography.headlineSmall)
    Button(onClick = confirmar, enabled = e.cliente != null && e.puedeContinuar, modifier = Modifier.fillMaxWidth()) { Text("Confirmar pedido") }
}

@Composable
fun DespachoScreen(e: RegistroEstado, listo: () -> Unit, asignar: () -> Unit, entregar: () -> Unit, nuevo: () -> Unit) {
    val p = e.pedido ?: return
    Text("Estado del pedido", color = TextoPrincipal, style = MaterialTheme.typography.headlineSmall)
    Text("Pedido #${p.numero}", color = TextoPrincipal)
    Text("Cliente: ${p.cliente}", color = TextoPrincipal)
    Text("Estado: ${p.estado.etiqueta}", color = TextoPrincipal)
    Text("Total: ${formatoPesos(p.total)}", color = TextoPrincipal)
    when (p.estado) {
        EstadoPedido.EN_PREPARACION -> Button(onClick = listo, modifier = Modifier.fillMaxWidth()) { Text("Marcar como listo") }
        EstadoPedido.LISTO -> Button(onClick = asignar, modifier = Modifier.fillMaxWidth()) { Text("Asignar repartidor") }
        else -> Unit
    }
    HorizontalDivider()
    Text("Repartidores", color = TextoPrincipal, style = MaterialTheme.typography.titleLarge)
    e.repartidores.forEach { r ->
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SuperficieOscura)) {
            Column(Modifier.padding(12.dp)) {
                Text("${r.nombre} · ${r.distanciaKm} km", color = TextoPrincipal)
                Text(if (r.disponible) "Disponible" else "Ocupado", color = TextoSecundario)
                if (r.asignado && p.estado == EstadoPedido.EN_CAMINO) OutlinedButton(onClick = entregar) { Text("Entregado") }
            }
        }
    }
    if (p.estado == EstadoPedido.ENTREGADO) Button(onClick = nuevo, modifier = Modifier.fillMaxWidth()) { Text("Nuevo pedido") }
}
