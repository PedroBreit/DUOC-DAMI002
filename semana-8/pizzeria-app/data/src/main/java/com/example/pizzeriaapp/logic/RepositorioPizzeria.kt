package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.domain.Pedido

data class ResumenPizzeria(
    val totalClientes: Int = 0,
    val totalPedidos: Int = 0,
    val ultimoCliente: String = "Sin clientes registrados"
)

class RepositorioPizzeria(private val ultimoNumeroAnterior: Int = 0) : PizzeriaRepository {
    private val clientes = mutableListOf<Cliente>()
    private val pedidos = mutableListOf<Pedido>()

    override fun registrarCliente(cliente: Cliente): Boolean {
        if (clientes.any { it == cliente }) return false
        clientes.add(cliente)
        return true
    }

    override fun registrarPedido(pedido: Pedido): Boolean {
        if (pedidos.any { it.numero == pedido.numero }) return false
        require(clientes.any { it == pedido.cliente }) {
            "El cliente debe estar registrado."
        }
        pedidos.add(pedido)
        return true
    }

    override fun obtenerClientes(): List<Cliente> = clientes.toList()
    override fun obtenerPedidos(): List<Pedido> = pedidos.toList()
    override fun siguienteNumeroPedido(): Int = maxOf(ultimoNumeroAnterior, pedidos.maxOfOrNull { it.numero } ?: 0) + 1
    override fun totalClientes(): Int = clientes.size
    override fun totalPedidos(): Int = pedidos.size
    override fun ultimoClienteRegistrado(): String = clientes.lastOrNull()?.nombre ?: "Sin clientes registrados"
    override fun obtenerResumen(): ResumenPizzeria = ResumenPizzeria(
        totalClientes = totalClientes(),
        totalPedidos = totalPedidos(),
        ultimoCliente = ultimoClienteRegistrado()
    )
}
