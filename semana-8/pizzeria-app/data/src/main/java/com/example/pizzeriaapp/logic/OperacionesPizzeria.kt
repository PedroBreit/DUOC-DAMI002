package com.example.pizzeriaapp.logic

import com.example.pizzeriaapp.domain.*
import java.time.LocalDate

// Model: business rules, independent of Compose and Android.
class OperacionesPizzeria(
    private val repositorio: PizzeriaRepository,
    cantidades: Map<String, Int> = GestionPizzeria.STOCK_INICIAL,
    repartidoresIniciales: List<Repartidor> = listOf(
        Repartidor("Carla", "+56911111111", 3.0),
        Repartidor("Diego", "+56922222222", 1.2)
    ),
    asignacionesIniciales: Map<Int, String> = emptyMap()
) {
    private val gestion = GestionPizzeria(cantidades)
    private val repartidores = repartidoresIniciales.toMutableList()
    private val asignaciones = asignacionesIniciales.mapValues { (_, contacto) ->
        repartidores.single { it.contacto == contacto }.also { it.marcarOcupado() }
    }.toMutableMap()

    fun stock(): Map<String, Int> = gestion.inventario.existenciasActuales()
    fun faltantes(productos: List<Producto>) = gestion.faltantes(productos)
    fun puedeAgregar(productos: List<Producto>) =
        cantidadPermitida(productos.size) && faltantes(productos).isEmpty()

    fun totales(productos: List<Producto>, fecha: LocalDate) = calcularTotales(productos, fecha)

    fun registrarCliente(nombre: String, telefono: String, correo: String): Cliente {
        require(nombre.isNotBlank()) { "Ingresa el nombre." }
        val cliente = Cliente(nombre.trim(), telefono, correo)
        require(repositorio.registrarCliente(cliente)) { "El cliente ya existe." }
        return cliente
    }

    fun confirmar(cliente: Cliente, productos: List<Producto>, fecha: LocalDate, notas: String = ""): Pedido {
        require(repositorio.obtenerClientes().contains(cliente)) { "El cliente debe estar registrado." }
        require(cantidadPermitida(productos.size)) { "El pedido debe tener entre 1 y 100 productos." }
        require(faltantes(productos).isEmpty()) { "Ingredientes insuficientes." }
        val pedido = Pedido(
            repositorio.siguienteNumeroPedido(), cliente, productos.toList(),
            notas = notas.trim().ifBlank { null }, fecha = fecha
        )
        check(repositorio.registrarPedido(pedido)) { "El pedido ya existe." }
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
        val elegido = requireNotNull(gestion.asignarRepartidor(pedido, repartidores)) {
            "No hay repartidores disponibles."
        }
        asignaciones[pedido.numero] = elegido
        return elegido.nombre
    }

    fun entregar(pedido: Pedido): String {
        val elegido = requireNotNull(asignaciones[pedido.numero]) { "No hay repartidor asignado." }
        pedido.cambiarEstado(EstadoPedido.ENTREGADO)
        elegido.marcarEntregado()
        asignaciones.remove(pedido.numero)
        return elegido.nombre
    }

    fun cancelar(pedido: Pedido) {
        require(pedido.estado == EstadoPedido.EN_PREPARACION || pedido.estado == EstadoPedido.LISTO) {
            "Solo se puede cancelar antes del despacho."
        }
        if (pedido.estado == EstadoPedido.EN_PREPARACION) {
            val cantidades = gestion.verificarDisponibilidad(pedido.productos)
            val actual = stock()
            require(cantidades.all { (ingrediente, cantidad) ->
                actual.getValue(ingrediente) <= Int.MAX_VALUE - cantidad
            }) { "No hay capacidad para devolver los ingredientes al inventario." }
            cantidades.forEach(gestion::reabastecer)
        }
        pedido.cambiarEstado(EstadoPedido.CANCELADO)
    }

    fun registrarRepartidor(nombre: String, telefono: String, distanciaKm: Double) {
        require(nombre.isNotBlank()) { "Ingresa el nombre." }
        val contacto = validarTelefono(telefono)
        require(distanciaKm.isFinite() && distanciaKm in 0.0..100.0) {
            "Ingresa una distancia entre 0 y 100 km."
        }
        val digitos = contacto.filter(Char::isDigit)
        require(repartidores.none { it.contacto.filter(Char::isDigit) == digitos }) {
            "Ya hay un repartidor con ese teléfono."
        }
        repartidores += Repartidor(nombre.trim(), contacto, distanciaKm)
    }

    fun repartidoresActuales(): List<RepartidorInfo> = repartidores.map { repartidor ->
        val numero = asignaciones.entries.firstOrNull { it.value === repartidor }?.key
        RepartidorInfo(
            repartidor.nombre, repartidor.distanciaKm, repartidor.disponible,
            numero != null, repartidor.contacto, numero
        )
    }
}

data class RepartidorInfo(
    val nombre: String,
    val distanciaKm: Double,
    val disponible: Boolean,
    val asignado: Boolean,
    val contacto: String,
    val numeroPedido: Int?
)
