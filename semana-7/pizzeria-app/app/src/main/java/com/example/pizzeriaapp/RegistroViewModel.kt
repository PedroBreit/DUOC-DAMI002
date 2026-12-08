package com.example.pizzeriaapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.domain.*
import com.example.pizzeriaapp.logic.*
import java.time.LocalDate

data class ProductoSeleccion(val producto: Producto, val cantidad: Int, val faltantes: Map<String, Int>, val puedeAgregar: Boolean)
data class PedidoInfo(val numero: Int, val cliente: String, val estado: EstadoPedido, val total: Int)
data class RegistroEstado(
    val destino: Int = 0, val aviso: String = "", val carrito: List<Producto> = emptyList(),
    val cliente: Cliente? = null, val pedido: PedidoInfo? = null,
    val nombre: String = "", val telefono: String = "", val correo: String = "",
    val formulario: Boolean = false, val errorFormulario: String = "",
    val stock: Map<String, Int> = emptyMap(), val cantidades: Map<String, String> = emptyMap(),
    val repartidores: List<RepartidorInfo> = emptyList(), val seleccion: List<ProductoSeleccion> = emptyList(),
    val totales: Totales = Totales(0,0,0,0), val puedeContinuar: Boolean = false,
    val reposicionValida: Map<String, Boolean> = emptyMap(), val detalle: List<String> = emptyList(),
    val fecha: LocalDate = LocalDate.now()
)

class RegistroViewModel(private val session: PizzeriaSession, private val catalogo: CatalogoRepository) : ViewModel() {
    private val repositorio = session.repositorio
    private val operaciones = OperacionesPizzeria(repositorio)
    private var pedidoActual: Pedido? = null
    private val _clientes = MutableLiveData(repositorio.obtenerClientes())
    val clientes: LiveData<List<Cliente>> = _clientes
    var estado by mutableStateOf(RegistroEstado())
        private set
    init { actualizar() }
    private fun actualizar() {
        val carrito = estado.carrito
        estado = estado.copy(
            stock = operaciones.stock(), detalle = carrito.groupingBy { it.nombre to it.precio }.eachCount().map { (p,n) -> "${p.first} x $n - ${formatoPesos(p.second*n)}" }, repartidores = operaciones.repartidoresActuales(),
            seleccion = catalogo.obtenerProductos().map { p -> ProductoSeleccion(p, carrito.count { it == p }, operaciones.faltantes(carrito + p), operaciones.puedeAgregar(carrito + p)) },
            totales = operaciones.totales(carrito, estado.fecha),
            puedeContinuar = carrito.isNotEmpty() && operaciones.faltantes(carrito).isEmpty(),
            pedido = pedidoActual?.let { PedidoInfo(it.numero, it.cliente.nombre, it.estado, it.calcularTotal().total) }
        )
    }
    fun navegar(destino: Int) {
        estado = estado.copy(destino = destino, aviso = "")
        if (destino == 6) cargarClientes()
        if (destino == 8) session.actualizar("Generando resumen...")
    }
    fun volver() {
        when (estado.destino) {
            1 -> navegar(0); 2 -> navegar(1); 3 -> navegar(2)
            4 -> if (estado.pedido?.estado == EstadoPedido.ENTREGADO) nuevoPedido() else aviso("Finaliza el despacho antes de volver al inicio.")
            5,6,7,8 -> navegar(0)
        }
    }
    private fun aviso(texto: String) { estado = estado.copy(aviso = texto) }
    fun agregar(p: Producto) {
        if (operaciones.puedeAgregar(estado.carrito + p)) { estado = estado.copy(carrito = estado.carrito + p); actualizar() }
    }
    fun quitar(p: Producto) { estado = estado.copy(carrito = estado.carrito - p); actualizar() }
    fun elegirCliente(c: Cliente) { estado = estado.copy(cliente = c, aviso = "") }
    fun abrirFormulario() { estado = estado.copy(formulario = true, nombre = "", telefono = "", correo = "", errorFormulario = "", aviso = "") }
    fun cerrarFormulario() { estado = estado.copy(formulario = false, errorFormulario = "") }
    fun nombre(v: String) { estado = estado.copy(nombre = v, errorFormulario = "") }
    fun telefono(v: String) { estado = estado.copy(telefono = v, errorFormulario = "") }
    fun correo(v: String) { estado = estado.copy(correo = v, errorFormulario = "") }
    fun guardarCliente() {
        try {
            val c = operaciones.registrarCliente(estado.nombre, estado.telefono, estado.correo)
            _clientes.value = repositorio.obtenerClientes()
            session.actualizar("Actualizando clientes...")
            if (estado.destino == 2) elegirCliente(c)
            cerrarFormulario(); aviso("Cliente registrado correctamente.")
        } catch (e: IllegalArgumentException) { estado = estado.copy(errorFormulario = e.message ?: "Datos inválidos.") }
    }
    fun cargarClientes() { _clientes.value = repositorio.obtenerClientes(); session.actualizar("Cargando clientes...") }
    fun cargarPedidos() { session.actualizar("Actualizando pedidos...") }
    fun confirmar() {
        if (pedidoActual != null) return
        try {
            val cliente = requireNotNull(estado.cliente) { "Selecciona un cliente." }
            pedidoActual = operaciones.confirmar(cliente, estado.carrito, estado.fecha)
            estado = estado.copy(carrito = emptyList(), destino = 4, aviso = "Pedido confirmado.")
            actualizar(); cargarPedidos()
        } catch (e: IllegalArgumentException) { aviso(e.message ?: "No fue posible confirmar.") }
        catch (e: IllegalStateException) { aviso(e.message ?: "No fue posible confirmar.") }
    }
    fun cantidad(ingrediente: String, texto: String) {
        if (texto.length <= 5 && texto.all { it.isDigit() }) estado = estado.copy(cantidades = estado.cantidades + (ingrediente to texto), reposicionValida = estado.reposicionValida + (ingrediente to (texto.toIntOrNull()?.let { it in 1..10000 } == true)))
    }
    fun reponer(ingrediente: String) {
        try {
            val n = operaciones.reponer(ingrediente, estado.cantidades[ingrediente].orEmpty())
            estado = estado.copy(cantidades = estado.cantidades + (ingrediente to ""), reposicionValida = estado.reposicionValida + (ingrediente to false), aviso = "Se agregaron $n unidades de $ingrediente."); actualizar()
        } catch (e: IllegalArgumentException) { aviso(e.message ?: "Cantidad inválida.") }
    }
    fun marcarListo() = cambiarPedido { operaciones.marcarListo(it); "Pedido listo para despacho." }
    fun asignar() = cambiarPedido { "Repartidor asignado: ${operaciones.asignar(it)}" }
    fun entregar() = cambiarPedido { "Pedido entregado. ${operaciones.entregar(it)} quedó disponible." }
    private fun cambiarPedido(accion: (Pedido) -> String) {
        val p = pedidoActual ?: return
        try { aviso(accion(p)); actualizar(); cargarPedidos() }
        catch (e: IllegalArgumentException) { aviso(e.message ?: "Operación inválida.") }
    }
    fun nuevoPedido() { if (pedidoActual?.estado != EstadoPedido.ENTREGADO) return; pedidoActual = null; estado = RegistroEstado(); actualizar() }
}
