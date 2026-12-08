@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.pizzeriaapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.logic.RepartidorInfo
import com.example.pizzeriaapp.logic.formatearTelefono
import java.text.NumberFormat
import java.util.Locale

class RepartidoresActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PizzeriaApplication
        setContent {
            ConTema(app) {
                val modelo: PedidosViewModel = viewModel(factory = app.factory)
                val ui by modelo.ui.collectAsStateWithLifecycle()
                RepartidoresScreen(ui, ::finish, ::llamar, ::abrirPedido, modelo::registrarRepartidor, modelo::consumirMensaje)
            }
        }
    }

    private fun llamar(contacto: String) {
        val numero = "+" + contacto.filter(Char::isDigit)
        try {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", numero, null)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, "No hay una aplicación de teléfono disponible.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirPedido(numero: Int) {
        startActivity(Intent(this, PedidosActivity::class.java).putExtra(PedidosActivity.EXTRA_PEDIDO, numero))
    }
}

@Composable
private fun RepartidoresScreen(
    ui: OperacionUi, volver: () -> Unit, llamar: (String) -> Unit, abrir: (Int) -> Unit,
    registrar: (String, String, Double) -> String?, consumir: () -> Unit
) {
    var formulario by rememberSaveable { mutableStateOf(false) }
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
                title = { Text("Repartidores") },
                navigationIcon = { BotonVolver(volver) },
                actions = {
                    IconButton(onClick = { formulario = true }) { Icon(Icons.Default.Add, "Registrar repartidor") }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { insets ->
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 850.dp).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val orden = ui.repartidores.sortedBy { it.distanciaKm }
                items(orden, key = RepartidorInfo::contacto) { repartidor ->
                    RepartidorCard(repartidor, llamar, abrir)
                }
            }
        }
    }
    if (formulario) FormularioRepartidor({ formulario = false }, registrar)
}

@Composable
private fun RepartidorCard(repartidor: RepartidorInfo, llamar: (String) -> Unit, abrir: (Int) -> Unit) {
    val distancia = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL")).format(repartidor.distanciaKm)
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(repartidor.nombre, style = MaterialTheme.typography.titleLarge)
            Text(if (repartidor.disponible) "Disponible" else "En reparto", color = MaterialTheme.colorScheme.primary)
            Text("$distancia km · ${repartidor.contacto}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            repartidor.numeroPedido?.let { numero ->
                OutlinedButton(onClick = { abrir(numero) }) { Text("Ver pedido #$numero") }
            }
            TextButton(onClick = { llamar(repartidor.contacto) }) {
                Icon(Icons.Default.Phone, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Llamar")
            }
        }
    }
}

@Composable
private fun FormularioRepartidor(cerrar: () -> Unit, guardar: (String, String, Double) -> String?) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var distancia by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val km = distancia.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in 0.0..100.0 }
    val telefonoValido = formatearTelefono(telefono) != null
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("Nuevo repartidor") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(nombre, { nombre = it.take(120); error = null }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(
                    telefono, { telefono = it.take(32); error = null }, label = { Text("Teléfono") }, singleLine = true,
                    isError = telefono.isNotEmpty() && !telefonoValido,
                    supportingText = { Text("Ejemplo: +56 9 1234 5678") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                OutlinedTextField(
                    distancia, { distancia = it.take(8); error = null }, label = { Text("Distancia en km") }, singleLine = true,
                    isError = distancia.isNotEmpty() && km == null,
                    supportingText = { Text("Entre 0 y 100 km") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    km?.let {
                        error = guardar(nombre, telefono, it)
                        if (error == null) cerrar()
                    }
                },
                enabled = nombre.isNotBlank() && telefonoValido && km != null
            ) { Text("Registrar") }
        },
        dismissButton = { TextButton(onClick = cerrar) { Text("Cancelar") } }
    )
}
