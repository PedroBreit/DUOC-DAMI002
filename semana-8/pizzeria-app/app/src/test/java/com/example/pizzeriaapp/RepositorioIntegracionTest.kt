package com.example.pizzeriaapp

import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.domain.Pedido
import com.example.pizzeriaapp.logic.CatalogoLocal
import com.example.pizzeriaapp.logic.RepositorioPizzeria
import org.junit.Assert.*
import org.junit.Test

class RepositorioIntegracionTest {
    @Test fun registroActualizaResumenCompartido() {
        val repo = RepositorioPizzeria()
        val session = PizzeriaSession(repo)
        val cliente = Cliente("Ana Perez", "+56 (912) 345-6789", "ana@example.com")
        assertTrue(session.repositorio.registrarCliente(cliente))
        assertFalse(session.repositorio.registrarCliente(cliente))
        val producto = CatalogoLocal().obtenerProductos().first()
        assertTrue(session.repositorio.registrarPedido(Pedido(1, cliente, listOf(producto))))
        assertEquals(1, repo.obtenerResumen().totalClientes)
        assertEquals(1, repo.obtenerResumen().totalPedidos)
        assertEquals(2, repo.siguienteNumeroPedido())
        session.actualizar("Actualizando pedidos...")
        assertEquals(1L, session.cambios.value.revision)
    }

    @Test fun catalogoConservaProductosYPrecios() {
        val catalogo = CatalogoLocal().obtenerProductos()
        assertEquals(listOf("Margarita", "Pepperoni", "Vegetariana"), catalogo.map { it.nombre })
        assertEquals(listOf(8000, 10000, 9000), catalogo.map { it.precio })
    }
}
