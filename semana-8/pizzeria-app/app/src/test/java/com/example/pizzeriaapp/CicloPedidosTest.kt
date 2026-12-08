package com.example.pizzeriaapp

import com.example.pizzeriaapp.domain.EstadoPedido
import com.example.pizzeriaapp.logic.CatalogoLocal
import com.example.pizzeriaapp.logic.OperacionesPizzeria
import com.example.pizzeriaapp.logic.RepositorioPizzeria
import com.example.pizzeriaapp.logic.formatearTelefono
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class CicloPedidosTest {
    private val repo = RepositorioPizzeria()
    private val operaciones = OperacionesPizzeria(repo)
    private val cliente = operaciones.registrarCliente("Sofía", "+56 9 1234 5678", "sofia@example.com")
    private val pizza = CatalogoLocal().obtenerProductos().first()
    private val fecha = LocalDate.of(2026, 11, 15)

    @Test
    fun cadaRepartidorTieneUnaAsignacionIndependiente() {
        val primero = operaciones.confirmar(cliente, listOf(pizza), fecha)
        val segundo = operaciones.confirmar(cliente, listOf(pizza), fecha)
        operaciones.marcarListo(primero)
        operaciones.marcarListo(segundo)
        assertEquals("Diego", operaciones.asignar(primero))
        assertEquals("Carla", operaciones.asignar(segundo))
        assertEquals("Diego", operaciones.entregar(primero))
        assertEquals(EstadoPedido.EN_CAMINO, segundo.estado)
        assertEquals(segundo.numero, operaciones.repartidoresActuales().single { !it.disponible }.numeroPedido)
        assertEquals("Carla", operaciones.entregar(segundo))
        assertTrue(operaciones.repartidoresActuales().all { it.disponible })
    }

    @Test
    fun cancelacionDevuelveStockSoloAntesDePrepararYPuedeEjecutarseUnaVez() {
        val stockInicial = operaciones.stock()
        val reservado = operaciones.confirmar(cliente, listOf(pizza), fecha)
        operaciones.cancelar(reservado)
        assertEquals(EstadoPedido.CANCELADO, reservado.estado)
        assertEquals(stockInicial, operaciones.stock())
        assertThrows(IllegalArgumentException::class.java) { operaciones.cancelar(reservado) }
        assertEquals(stockInicial, operaciones.stock())

        val cocinado = operaciones.confirmar(cliente, listOf(pizza), fecha)
        operaciones.marcarListo(cocinado)
        val stockConsumido = operaciones.stock()
        operaciones.cancelar(cocinado)
        assertEquals(stockConsumido, operaciones.stock())
    }

    @Test
    fun conservaTelefonoAnteriorYValidaMovilChileno() {
        assertEquals("+56 (912) 345-6789", formatearTelefono("+569123456789"))
        assertEquals("+56 9 1234 5678", formatearTelefono("+56912345678"))
        assertNull(formatearTelefono("f+56912345678"))
    }

    @Test
    fun conservaPromocionYEvitaReutilizarNumeroHistorico() {
        val anterior = RepositorioPizzeria(45)
        val nueva = OperacionesPizzeria(anterior)
        val persona = nueva.registrarCliente("Juan", "+56987654321", "juan@example.com")
        val pedido = nueva.confirmar(persona, listOf(pizza), fecha, "  Sin sal  ")
        assertEquals(46, pedido.numero)
        assertEquals("Sin sal", pedido.notas)
        assertEquals(400, pedido.calcularTotal().descuento)
        assertEquals(9044, pedido.calcularTotal().total)
    }

    @Test
    fun altaDeRepartidorSeUsaEnElDespacho() {
        operaciones.registrarRepartidor("Marta", "+56912445678", 0.4)
        assertThrows(IllegalArgumentException::class.java) {
            operaciones.registrarRepartidor("Duplicado", "+56 9 1244 5678", 1.0)
        }
        val pedido = operaciones.confirmar(cliente, listOf(pizza), fecha)
        operaciones.marcarListo(pedido)
        assertEquals("Marta", operaciones.asignar(pedido))
    }
}
