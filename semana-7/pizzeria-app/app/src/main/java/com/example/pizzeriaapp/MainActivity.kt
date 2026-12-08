package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.logic.ResumenPizzeria
import com.example.pizzeriaapp.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PizzeriaAppTheme { PizzaAppPrincipal((application as PizzeriaApplication).factory) } }
    }
}

fun formatoPesos(valor: Int): String = "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor)

@Composable
fun PizzaAppPrincipal(factory: ViewModelProvider.Factory) {
    val main: MainViewModel = viewModel(factory = factory)
    val registro: RegistroViewModel = viewModel(factory = factory)
    val consulta: ConsultaViewModel = viewModel(factory = factory)
    val resumen by main.resumen.observeAsState(ResumenPizzeria())
    val cargando by main.cargando.observeAsState(false)
    val mensaje by main.mensajeCarga.observeAsState("")
    val error by main.errorCarga.observeAsState("")
    val clientes by registro.clientes.observeAsState(emptyList())
    val catalogo by consulta.productos.observeAsState(emptyList())
    val estado = registro.estado
    NavegacionAnimada(estado.destino, registro::volver) { pantalla ->
        Column(Modifier.fillMaxSize().background(FondoOscuro).safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (pantalla) {
                0 -> {
                    MenuPrincipal(registro::navegar)
                    Text("Bienvenido a PizzaApp", style = MaterialTheme.typography.headlineLarge, color = TextoPrincipal)
                    Text("Sistema de gestión de pedidos, inventario y despacho", color = TextoSecundario)
                    ResumenScreen(resumen, cargando, mensaje, error, main::generarResumen)
                    Button(onClick = { registro.navegar(1) }, modifier = Modifier.fillMaxWidth()) { Text("Ingresar pedido") }
                    OutlinedButton(onClick = { registro.navegar(5) }, modifier = Modifier.fillMaxWidth()) { Text("Gestionar inventario") }
                }
                1 -> SeleccionScreen(estado, registro::agregar, registro::quitar, registro::volver, { registro.navegar(2) })
                2, 6 -> ClientesScreen(estado, clientes, pantalla == 2, registro::elegirCliente, registro::abrirFormulario, registro::cerrarFormulario, registro::nombre, registro::telefono, registro::correo, registro::guardarCliente, registro::volver, { registro.navegar(3) })
                3 -> ConfirmacionScreen(estado, registro::volver, registro::confirmar)
                4 -> {
                    if (cargando) IndicadorCarga(mensaje = mensaje)
                    if (error.isNotBlank()) { Text(error, color = ColorError); OutlinedButton(onClick = registro::cargarPedidos) { Text("Reintentar") } }
                    DespachoScreen(estado, registro::marcarListo, registro::asignar, registro::entregar, registro::nuevoPedido)
                }
                5 -> PantallaInventario(estado, registro::cantidad, registro::reponer, registro::volver)
                7 -> ProductosScreen(catalogo, registro::volver, { registro.navegar(1) })
                8 -> { Encabezado("Resumen general", registro::volver); ResumenScreen(resumen, cargando, mensaje, error, main::generarResumen) }
            }
            if (estado.aviso.isNotBlank()) Text(estado.aviso, color = TextoPrincipal)
        }
    }
}

@Composable
fun BotonVolver(onClick: () -> Unit) { IconButton(onClick = onClick) { Text("<", color = TextoPrincipal, style = MaterialTheme.typography.headlineMedium) } }

@Composable
fun Encabezado(titulo: String, volver: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) { BotonVolver(volver); Text(titulo, color = TextoPrincipal, style = MaterialTheme.typography.headlineSmall) }
}
