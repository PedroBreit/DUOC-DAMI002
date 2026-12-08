package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val app get() = application as PizzeriaApplication
    private val pedirAvisos = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConTema(app) {
                PizzaAppPrincipal(app.factory, it, app.preferencias::alternar, ::ajustarNotificaciones, ::abrirPedidos) {
                    startActivity(Intent(this, RepartidoresActivity::class.java))
                }
            }
        }
        if (savedInstanceState == null) procesarEnlace(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarEnlace(intent)
    }

    private fun abrirPedidos(numero: Int?) {
        startActivity(Intent(this, PedidosActivity::class.java).apply {
            if (numero != null) putExtra(PedidosActivity.EXTRA_PEDIDO, numero)
        })
    }

    private fun procesarEnlace(intent: Intent) {
        val uri = intent.data ?: return
        if (intent.action != Intent.ACTION_VIEW || uri.scheme != "pizzeria" || uri.host != "pedido") return
        if (uri.pathSegments.isEmpty() && uri.getQueryParameter("numero") == null) {
            abrirPedidos(null)
        } else {
            val numero = numeroDeEnlace(uri)
            if (numero != null) abrirPedidos(numero)
            else android.widget.Toast.makeText(this, "Enlace de pedido inválido", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun ajustarNotificaciones() {
        if (Build.VERSION.SDK_INT >= 33 && !PedidoNotificationService.tienePermiso(this)) {
            val prefs = getPreferences(MODE_PRIVATE)
            if (!prefs.getBoolean("pidio_notificaciones", false) || shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                prefs.edit().putBoolean("pidio_notificaciones", true).apply()
                pedirAvisos.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
    }
}

internal fun numeroDeEnlace(uri: Uri): Int? {
    if (uri.scheme != "pizzeria" || uri.host != "pedido") return null
    val texto = when (uri.pathSegments.size) {
        0 -> uri.getQueryParameter("numero")
        1 -> uri.pathSegments.single()
        else -> null
    }
    return texto?.toIntOrNull()?.takeIf { it > 0 }
}

@Composable
internal fun ComponentActivity.ConTema(app: PizzeriaApplication, content: @Composable (Boolean) -> Unit) {
    val oscuro by app.preferencias.oscuro.collectAsStateWithLifecycle()
    SideEffect {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !oscuro
            isAppearanceLightNavigationBars = !oscuro
        }
    }
    PizzeriaAppTheme(oscuro) { content(oscuro) }
}

fun formatoPesos(valor: Int): String =
    "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor)

@Composable
fun PizzaAppPrincipal(
    factory: ViewModelProvider.Factory,
    oscuro: Boolean,
    alternarTema: () -> Unit,
    notificaciones: () -> Unit,
    pedidos: (Int?) -> Unit,
    repartidores: () -> Unit
) {
    val main: MainViewModel = viewModel(factory = factory)
    val registro: RegistroViewModel = viewModel(factory = factory)
    val consulta: ConsultaViewModel = viewModel(factory = factory)
    val tablero by main.tablero.collectAsStateWithLifecycle()
    val clientes by registro.clientes.observeAsState(emptyList())
    val catalogo by consulta.productos.observeAsState(emptyList())
    val estado = registro.estado
    val navegar: (Int) -> Unit = {
        when (it) {
            9 -> pedidos(null)
            10 -> repartidores()
            else -> registro.navegar(it)
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val amplio = maxWidth >= 700.dp
        val mostrarSecciones = estado.destino !in 1..4
        Scaffold(
            topBar = { MenuPrincipal(oscuro, alternarTema, notificaciones, navegar) },
            bottomBar = { if (mostrarSecciones && !amplio) BarraSecciones(estado.destino, navegar) }
        ) { insets ->
            Row(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
                if (mostrarSecciones && amplio) RailSecciones(estado.destino, navegar)
                NavegacionAnimada(estado.destino, registro::volver, Modifier.weight(1f).fillMaxHeight()) { pantalla ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                        Column(
                            Modifier.widthIn(max = 1080.dp).fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .imePadding().padding(horizontal = if (amplio) 26.dp else 16.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            when (pantalla) {
                                0 -> InicioScreen(tablero, navegar, main::actualizar)
                                1 -> SeleccionScreen(estado, registro::agregar, registro::quitar, registro::volver) { navegar(2) }
                                2, 6 -> ClientesScreen(
                                    estado, clientes, pantalla == 2, registro::elegirCliente, registro::abrirFormulario,
                                    registro::cerrarFormulario, registro::nombre, registro::telefono, registro::correo,
                                    registro::guardarCliente, registro::volver
                                ) { navegar(3) }
                                3 -> ConfirmacionScreen(estado, registro::volver, registro::confirmar, registro::notas)
                                4 -> estado.pedido?.let {
                                    Encabezado("Pedido #${it.numero}", registro::volver)
                                    Text("Pedido registrado para ${it.cliente}.")
                                    Button(onClick = { pedidos(it.numero) }) { Text("Ver pedido y despacho") }
                                    OutlinedButton(onClick = registro::nuevoPedido) { Text("Nuevo pedido") }
                                }
                                5 -> PantallaInventario(estado, registro::cantidad, registro::reponer, registro::volver)
                                7 -> ProductosScreen(catalogo, registro::volver) { navegar(1) }
                                8 -> {
                                    Encabezado("Resumen general", registro::volver)
                                    ResumenScreen(tablero, main::actualizar)
                                }
                            }
                            if (estado.aviso.isNotBlank()) {
                                Text(
                                    estado.aviso, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BotonVolver(onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver") }
}

@Composable
fun Encabezado(titulo: String, volver: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BotonVolver(volver)
        Text(titulo, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
    }
}
