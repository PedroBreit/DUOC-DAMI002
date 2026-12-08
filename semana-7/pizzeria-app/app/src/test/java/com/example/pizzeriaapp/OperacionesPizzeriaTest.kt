package com.example.pizzeriaapp

import com.example.pizzeriaapp.domain.EstadoPedido
import com.example.pizzeriaapp.logic.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class OperacionesPizzeriaTest {
    @Test fun pedidoConsumeStockYCompletaDespacho() {
        val repo = RepositorioPizzeria()
        val ops = OperacionesPizzeria(repo)
        val cliente = ops.registrarCliente("Ana", "+56 (912) 345-6789", "ana@example.com")
        val pizza = CatalogoLocal().obtenerProductos().first()
        val stock = ops.stock().getValue("Masa")
        val pedido = ops.confirmar(cliente, listOf(pizza), LocalDate.of(2026,12,8))
        assertEquals(stock - 1, ops.stock().getValue("Masa"))
        assertEquals(1, repo.obtenerResumen().totalPedidos)
        ops.marcarListo(pedido)
        assertEquals("Diego", ops.asignar(pedido))
        assertEquals(EstadoPedido.EN_CAMINO, pedido.estado)
        ops.entregar(pedido)
        assertEquals(EstadoPedido.ENTREGADO, pedido.estado)
        assertTrue(ops.repartidoresActuales().all { it.disponible })
    }
    @Test fun stockInsuficienteNoRegistraPedido() {
        val repo = RepositorioPizzeria()
        val ops = OperacionesPizzeria(repo)
        val cliente = ops.registrarCliente("Ana", "+56 (912) 345-6789", "ana@example.com")
        val pizza = CatalogoLocal().obtenerProductos()[1]
        val antes = ops.stock()
        try { ops.confirmar(cliente, listOf(pizza), LocalDate.now()); fail("Debe rechazar falta de stock") } catch (_: IllegalArgumentException) {}
        assertEquals(antes, ops.stock()); assertEquals(0, repo.totalPedidos())
        ops.reponer("Pepperoni", "2")
        assertTrue(ops.puedeAgregar(listOf(pizza)))
    }
    @Test fun clienteDuplicadoYCorreoInvalido() {
        val repo = RepositorioPizzeria(); val ops = OperacionesPizzeria(repo)
        ops.registrarCliente("Ana", "+56 (912) 345-6789", "ana@example.com")
        try { ops.registrarCliente("Ana", "+56 (912) 345-6789", "ana@example.com"); fail("Duplicado") } catch (_: IllegalArgumentException) {}
        try { ops.registrarCliente("Luis", "+56 (912) 345-6789", "invalido"); fail("Correo inválido") } catch (_: IllegalArgumentException) {}
        assertEquals(1, repo.totalClientes())
    }
}
