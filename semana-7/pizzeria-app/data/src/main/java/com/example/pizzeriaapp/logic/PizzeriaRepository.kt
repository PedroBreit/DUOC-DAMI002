package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.domain.Pedido

interface PizzeriaRepository {
    fun registrarCliente(cliente: Cliente): Boolean
    fun registrarPedido(pedido: Pedido): Boolean
    fun obtenerClientes(): List<Cliente>
    fun obtenerPedidos(): List<Pedido>
    fun siguienteNumeroPedido(): Int
    fun totalClientes(): Int
    fun totalPedidos(): Int
    fun ultimoClienteRegistrado(): String
    fun obtenerResumen(): ResumenPizzeria
}
