package com.example.pizzeriaapp

import android.Manifest
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PermissionInfo
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pizzeriaapp.domain.EstadoPedido
import com.example.pizzeriaapp.logic.CatalogoLocal
import java.io.File
import java.time.LocalDate
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Semana8IntegrationTest {
    private val app = ApplicationProvider.getApplicationContext<PizzeriaApplication>()

    @Test
    fun almacenamientoRestauraClienteStockYEnvioCompleto() {
        val nombre = "test-${UUID.randomUUID()}.json"
        val storage = PizzeriaStorage(app, nombre)
        try {
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                val session = PizzeriaSession.persistente(app, storage)
                val cliente = session.modificar("Cliente") {
                    it.registrarCliente("Prueba", "+56 9 5123 4567", "prueba@example.com")
                }
                val pizza = CatalogoLocal().obtenerProductos().first()
                val antes = session.operaciones.stock().getValue("Masa")
                val pedido = session.modificar("Confirmado") {
                    it.confirmar(cliente, listOf(pizza), LocalDate.of(2026, 11, 20), "Puerta lateral")
                }
                session.modificar("Listo") { it.marcarListo(pedido) }
                session.modificar("En camino") { it.asignar(pedido) }

                val nueva = PizzeriaSession.persistente(app, storage)
                val recuperado = requireNotNull(nueva.pedido(pedido.numero))
                assertEquals("Prueba", recuperado.cliente.nombre)
                assertEquals("Puerta lateral", recuperado.notas)
                assertEquals(pedido.calcularTotal(), recuperado.calcularTotal())
                assertEquals(EstadoPedido.EN_CAMINO, recuperado.estado)
                assertEquals(antes - 1, nueva.operaciones.stock().getValue("Masa"))
                assertEquals(pedido.numero, nueva.operaciones.repartidoresActuales().single { !it.disponible }.numeroPedido)
                nueva.modificar("Entregado") { it.entregar(recuperado) }

                val alFinal = PizzeriaSession.persistente(app, storage)
                assertEquals(EstadoPedido.ENTREGADO, alFinal.pedido(pedido.numero)?.estado)
                assertTrue(alFinal.operaciones.repartidoresActuales().all { it.disponible })
            }
        } finally {
            File(app.filesDir, nombre).delete()
        }
    }

    @Suppress("DEPRECATION")
    @Test
    fun proveedorSoloLecturaPublicaResumenYCsvMedianteUriAcotada() {
        val resolver = app.contentResolver
        requireNotNull(resolver.query(PedidosProvider.CONTENT_URI, null, null, null, null)).use {
            assertArrayEquals(arrayOf("_id", "numero", "estado", "total"), it.columnNames)
        }
        val info = requireNotNull(app.packageManager.resolveContentProvider(PedidosProvider.AUTHORITY, 0))
        val permiso = "com.example.pizzeriaapp.permission.READ_ORDERS"
        assertEquals(permiso, info.readPermission)
        assertEquals(permiso, info.writePermission)
        assertEquals(PermissionInfo.PROTECTION_SIGNATURE, app.packageManager.getPermissionInfo(permiso, 0).protectionLevel)
        assertThrows(UnsupportedOperationException::class.java) {
            resolver.delete(PedidosProvider.CONTENT_URI, null, null)
        }
        assertEquals("text/csv", resolver.getType(PedidosProvider.CSV_URI))
        requireNotNull(resolver.openInputStream(PedidosProvider.CSV_URI)).bufferedReader().use {
            assertEquals("numero,estado,total", it.readLine())
        }
        val exportar = intentExportarPedidos()
        assertEquals(Intent.ACTION_SEND, exportar.action)
        assertEquals(PedidosProvider.CSV_URI, exportar.clipData?.getItemAt(0)?.uri)
        assertTrue(exportar.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertTrue(exportar.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION == 0)
    }

    @Test
    fun intentsExplicitosYEnlaceSeleccionanLaActivityCorrecta() {
        assertNotNull(Intent(app, PedidosActivity::class.java).resolveActivity(app.packageManager))
        assertNotNull(Intent(app, RepartidoresActivity::class.java).resolveActivity(app.packageManager))
        val enlace = Uri.parse("pizzeria://pedido/42")
        assertEquals(42, numeroDeEnlace(enlace))
        assertNull(numeroDeEnlace(Uri.parse("pizzeria://pedido/-1")))
        assertNull(numeroDeEnlace(Uri.parse("pizzeria://pedido/42/99")))
        val abrir = Intent(Intent.ACTION_VIEW, enlace).addCategory(Intent.CATEGORY_BROWSABLE).setPackage(app.packageName)
        assertEquals(MainActivity::class.java.name, abrir.resolveActivity(app.packageManager)?.className)
    }

    @Test
    fun actualizacionDePaqueteRecargaDatosYNotificaObservadores() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val revision = app.session.cambios.value.revision
            ActualizacionReceiver().onReceive(app, Intent(Intent.ACTION_MY_PACKAGE_REPLACED))
            assertTrue(app.session.cambios.value.revision > revision)
            assertNull(app.session.errorLectura)
        }
    }

    @Test
    fun servicioPublicaAvisoConLaActivityVisibleYElAvisoPermaneceAlSalir() {
        if (Build.VERSION.SDK_INT >= 33 &&
            app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(app.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        val numero = 700_808
        val manager = app.getSystemService(NotificationManager::class.java)
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { PedidoNotificationService.notificar(it, numero, EstadoPedido.EN_CAMINO) }
                assertEquals("Tu pedido está en camino", textoAviso(manager, numero))
                scenario.onActivity { PedidoNotificationService.notificar(it, numero, EstadoPedido.ENTREGADO) }
            }
            assertEquals("Tu pedido fue entregado", textoAviso(manager, numero, "Tu pedido fue entregado"))
        } finally {
            manager.cancel("pedido", numero)
        }
    }

    private fun textoAviso(manager: NotificationManager, id: Int, esperado: String? = null): String? {
        val limite = SystemClock.elapsedRealtime() + 5_000
        do {
            val texto = manager.activeNotifications.firstOrNull { it.tag == "pedido" && it.id == id }
                ?.notification?.extras?.getCharSequence("android.text")?.toString()
            if (texto != null && (esperado == null || texto == esperado)) return texto
            SystemClock.sleep(75)
        } while (SystemClock.elapsedRealtime() < limite)
        return null
    }
}
