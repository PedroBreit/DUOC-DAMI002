package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.domain.*
import java.time.LocalDate

// Model: business rules, independent of Compose and Android.
class OperacionesPizzeria(private val repositorio: PizzeriaRepository) {
    private val gestion = GestionPizzeria()
    private val repartidores = listOf(
        Repartidor("Carla", "+56911111111", 3.0),
        Repartidor("Diego", "+56922222222", 1.2)
    )
    private var asignado: Repartidor? = null
    fun stock(): Map<String, Int> = gestion.inventario.existenciasActuales()
    fun faltantes(productos: List<Producto>) = gestion.faltantes(productos)
    fun puedeAgregar(productos: List<Producto>) = cantidadPermitida(productos.size) && faltantes(productos).isEmpty()
    fun totales(productos: List<Producto>, fecha: LocalDate) = calcularTotales(productos, fecha)
    fun registrarCliente(nombre: String, telefono: String, correo: String): Cliente {
        require(nombre.isNotBlank()) { "Ingresa el nombre." }
        val normalizado = requireNotNull(formatearTelefono(telefono)) { "Teléfono inválido: debe tener 12 dígitos." }
        require(correoEsValido(correo)) { "Correo electrónico inválido." }
        val cliente = Cliente(nombre.trim(), normalizado, correo)
        require(repositorio.registrarCliente(cliente)) { "El cliente ya existe." }
        return cliente
    }
    fun confirmar(cliente: Cliente, productos: List<Producto>, fecha: LocalDate): Pedido {
        require(repositorio.obtenerClientes().contains(cliente)) { "El cliente debe estar registrado." }
        require(cantidadPermitida(productos.size)) { "El pedido debe tener entre 1 y 100 productos." }
        require(faltantes(productos).isEmpty()) { "Ingredientes insuficientes." }
        val pedido = Pedido(repositorio.siguienteNumeroPedido(), cliente, productos.toList(), fecha = fecha)
        check(repositorio.registrarPedido(pedido)) { "El pedido ya existe." }
        // All operations execute sequentially on the UI thread; stock was checked above.
        check(gestion.confirmarPreparacion(productos))
        return pedido
    }
    fun reponer(ingrediente: String, entrada: String): Int {
        require(ingrediente in stock()) { "Ingrediente desconocido." }
        val cantidad = requireNotNull(entrada.toIntOrNull()) { "Cantidad inválida." }
        require(cantidad in 1..10000) { "Ingresa entre 1 y 10000 unidades." }
        require(stock().getValue(ingrediente) <= Int.MAX_VALUE - cantidad) { "Stock máximo excedido." }
        gestion.reabastecer(ingrediente, cantidad)
        return cantidad
    }
    fun marcarListo(pedido: Pedido) = pedido.cambiarEstado(EstadoPedido.LISTO)
    fun asignar(pedido: Pedido): String {
        require(pedido.estado == EstadoPedido.LISTO) { "El pedido debe estar listo." }
        val elegido = requireNotNull(gestion.asignarRepartidor(pedido, repartidores)) { "No hay repartidores disponibles." }
        asignado = elegido
        return elegido.nombre
    }
    fun entregar(pedido: Pedido): String {
        val elegido = requireNotNull(asignado) { "No hay repartidor asignado." }
        pedido.cambiarEstado(EstadoPedido.ENTREGADO)
        elegido.marcarEntregado()
        asignado = null
        return elegido.nombre
    }
    fun repartidoresActuales(): List<RepartidorInfo> = repartidores.map {
        RepartidorInfo(it.nombre, it.distanciaKm, it.disponible, it === asignado)
    }
}

data class RepartidorInfo(val nombre: String, val distanciaKm: Double, val disponible: Boolean, val asignado: Boolean)
