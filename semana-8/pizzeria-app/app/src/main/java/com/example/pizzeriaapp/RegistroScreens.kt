package com.example.pizzeriaapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.domain.Producto
import com.example.pizzeriaapp.logic.correoEsValido
import com.example.pizzeriaapp.logic.formatearTelefono

@Composable
fun SeleccionScreen(
    e: RegistroEstado, agregar: (Producto) -> Unit, quitar: (Producto) -> Unit,
    volver: () -> Unit, continuar: () -> Unit
) {
    Encabezado("Nuevo pedido", volver)
    Text("1 de 3 · Selecciona las pizzas", color = MaterialTheme.colorScheme.onSurfaceVariant)
    e.seleccion.forEach { item ->
        OutlinedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(item.producto.nombre, style = MaterialTheme.typography.titleLarge)
                Text(formatoPesos(item.producto.precio), color = MaterialTheme.colorScheme.primary)
                Text(item.producto.ingredientes.keys.joinToString(" · "))
                if (item.faltantes.isNotEmpty()) {
                    Text(
                        "Para agregar otra faltan " + item.faltantes.entries.joinToString { "${it.value} de ${it.key}" },
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { quitar(item.producto) }, enabled = item.cantidad > 0) {
                        Icon(Icons.Default.Remove, "Quitar ${item.producto.nombre}")
                    }
                    Text(item.cantidad.toString(), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { agregar(item.producto) }, enabled = item.puedeAgregar) {
                        Icon(Icons.Default.Add, "Agregar ${item.producto.nombre}")
                    }
                }
            }
        }
    }
    Text("${e.carrito.size} pizzas · Subtotal ${formatoPesos(e.totales.subtotal)}")
    Button(onClick = continuar, enabled = e.puedeContinuar, modifier = Modifier.fillMaxWidth()) { Text("Continuar") }
}

@Composable
fun ClientesScreen(
    e: RegistroEstado, clientes: List<Cliente>, seleccion: Boolean, elegir: (Cliente) -> Unit,
    abrir: () -> Unit, cerrar: () -> Unit, nombre: (String) -> Unit, telefono: (String) -> Unit,
    correo: (String) -> Unit, guardar: () -> Unit, volver: () -> Unit, continuar: () -> Unit
) {
    Encabezado(if (seleccion) "Seleccionar cliente" else "Clientes", volver)
    if (seleccion) Text("2 de 3 · Elige a quién corresponde el pedido", color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (clientes.isEmpty()) Text("Aún no hay clientes registrados.")
    clientes.forEach { cliente ->
        val elegido = e.cliente == cliente
        OutlinedCard(Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text(cliente.nombre) },
                supportingContent = { Text(cliente.correo + "\n" + cliente.contacto) },
                leadingContent = if (seleccion) {
                    { RadioButton(selected = elegido, onClick = null) }
                } else null,
                modifier = if (seleccion) {
                    Modifier.selectable(selected = elegido, onClick = { elegir(cliente) }, role = Role.RadioButton)
                } else Modifier
            )
        }
    }
    OutlinedButton(onClick = abrir, modifier = Modifier.fillMaxWidth()) { Text("Agregar cliente") }
    if (seleccion) {
        Button(onClick = continuar, enabled = e.cliente != null, modifier = Modifier.fillMaxWidth()) {
            Text("Continuar al resumen")
        }
    }
    if (e.formulario) {
        val correoValido = correoEsValido(e.correo)
        val telefonoValido = formatearTelefono(e.telefono) != null
        AlertDialog(
            onDismissRequest = cerrar,
            title = { Text("Nuevo cliente") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        e.nombre, nombre, label = { Text("Nombre completo") }, singleLine = true,
                        isError = e.nombre.isNotEmpty() && e.nombre.isBlank()
                    )
                    OutlinedTextField(
                        e.telefono, telefono, label = { Text("Teléfono") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = e.telefono.isNotEmpty() && !telefonoValido,
                        supportingText = { Text("Ejemplo: +56 9 1234 5678") }
                    )
                    OutlinedTextField(
                        e.correo, correo, label = { Text("Correo electrónico") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        isError = e.correo.isNotEmpty() && !correoValido,
                        supportingText = if (e.correo.isNotEmpty() && !correoValido) {
                            { Text("Usa un correo como nombre@dominio.com") }
                        } else null
                    )
                    if (e.errorFormulario.isNotBlank()) Text(e.errorFormulario, color = MaterialTheme.colorScheme.error)
                }
            },
            confirmButton = {
                Button(onClick = guardar, enabled = e.nombre.isNotBlank() && telefonoValido && correoValido) {
                    Text("Guardar cliente")
                }
            },
            dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } }
        )
    }
}

@Composable
fun ConfirmacionScreen(e: RegistroEstado, volver: () -> Unit, confirmar: () -> Unit, notas: (String) -> Unit) {
    Encabezado("Confirmar pedido", volver)
    Text("3 de 3 · Revisa el total y las observaciones", color = MaterialTheme.colorScheme.onSurfaceVariant)
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(e.cliente?.nombre.orEmpty(), style = MaterialTheme.typography.titleLarge)
            Text(e.fecha.toString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            e.detalle.forEach { Text(it) }
            HorizontalDivider()
            Text("Subtotal: ${formatoPesos(e.totales.subtotal)}")
            Text("Descuentos: ${formatoPesos(e.totales.descuento)}")
            Text("IVA (19%): ${formatoPesos(e.totales.impuestos)}")
            Text("Total: ${formatoPesos(e.totales.total)}", style = MaterialTheme.typography.headlineSmall)
        }
    }
    OutlinedTextField(
        value = e.notas, onValueChange = notas, label = { Text("Observaciones (opcional)") },
        supportingText = { Text("${e.notas.length}/200 caracteres") }, modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = confirmar, enabled = e.cliente != null && e.puedeContinuar,
        modifier = Modifier.fillMaxWidth()
    ) { Text("Confirmar pedido") }
}
