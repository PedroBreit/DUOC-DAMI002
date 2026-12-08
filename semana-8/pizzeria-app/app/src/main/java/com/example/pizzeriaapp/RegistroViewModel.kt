package com.example.pizzeriaapp

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.domain.Producto
import com.example.pizzeriaapp.domain.Totales
import com.example.pizzeriaapp.logic.CatalogoRepository
import com.example.pizzeriaapp.logic.cantidadPermitida
import java.time.LocalDate
import kotlinx.coroutines.launch

data class ProductoSeleccion(
    val producto: Producto,
    val cantidad: Int,
    val faltantes: Map<String, Int>,
    val puedeAgregar: Boolean
)

data class PedidoInfo(val numero: Int, val cliente: String)

data class RegistroEstado(
    val destino: Int = 0,
    val aviso: String = "",
    val carrito: List<Producto> = emptyList(),
    val cliente: Cliente? = null,
    val pedido: PedidoInfo? = null,
    val nombre: String = "",
    val telefono: String = "",
    val correo: String = "",
    val formulario: Boolean = false,
    val errorFormulario: String = "",
    val stock: Map<String, Int> = emptyMap(),
    val cantidades: Map<String, String> = emptyMap(),
    val seleccion: List<ProductoSeleccion> = emptyList(),
    val totales: Totales = Totales(0, 0, 0, 0),
    val puedeContinuar: Boolean = false,
    val reposicionValida: Map<String, Boolean> = emptyMap(),
    val detalle: List<String> = emptyList(),
    val fecha: LocalDate = LocalDate.now(),
    val notas: String = ""
)

class RegistroViewModel(
    private val session: PizzeriaSession,
    private val catalogo: CatalogoRepository
) : ViewModel() {
    private var numeroActual: Int? = null
    private val _clientes = MutableLiveData(session.repositorio.obtenerClientes())
    val clientes: LiveData<List<Cliente>> = _clientes
    var estado by mutableStateOf(RegistroEstado())
        private set

    init {
        actualizar()
        viewModelScope.launch {
            session.cambios.collect {
                _clientes.value = session.repositorio.obtenerClientes()
                actualizar()
            }
        }
    }

    private fun actualizar() {
        val operaciones = session.operaciones
        val carrito = estado.carrito
        val pedido = numeroActual?.let(session::pedido)
        estado = estado.copy(
            stock = operaciones.stock(),
            detalle = carrito.groupingBy { it.nombre to it.precio }.eachCount().map { (producto, cantidad) ->
                "${producto.first} × $cantidad · ${formatoPesos(producto.second * cantidad)}"
            },
            seleccion = catalogo.obtenerProductos().map { producto ->
                val propuesta = carrito + producto
                val faltantes = operaciones.faltantes(propuesta)
                ProductoSeleccion(
                    producto, carrito.count { it == producto }, faltantes,
                    cantidadPermitida(propuesta.size) && faltantes.isEmpty()
                )
            },
            totales = operaciones.totales(carrito, estado.fecha),
            puedeContinuar = carrito.isNotEmpty() && operaciones.faltantes(carrito).isEmpty(),
            pedido = pedido?.let { PedidoInfo(it.numero, it.cliente.nombre) }
        )
    }

    fun navegar(destino: Int) {
        val fecha = if (destino == 1 && estado.carrito.isEmpty()) LocalDate.now() else estado.fecha
        estado = estado.copy(destino = destino, fecha = fecha, aviso = "", formulario = false)
        actualizar()
    }

    fun volver() {
        when (estado.destino) {
            2 -> navegar(1)
            3 -> navegar(2)
            4 -> {
                numeroActual = null
                navegar(0)
            }
            else -> navegar(0)
        }
    }

    fun agregar(producto: Producto) {
        val propuesta = estado.carrito + producto
        if (session.operaciones.puedeAgregar(propuesta)) {
            estado = estado.copy(carrito = propuesta)
            actualizar()
        }
    }

    fun quitar(producto: Producto) {
        estado = estado.copy(carrito = estado.carrito - producto)
        actualizar()
    }

    fun elegirCliente(cliente: Cliente) {
        estado = estado.copy(cliente = cliente, aviso = "")
    }

    fun abrirFormulario() {
        estado = estado.copy(formulario = true, nombre = "", telefono = "", correo = "", errorFormulario = "", aviso = "")
    }

    fun cerrarFormulario() {
        estado = estado.copy(formulario = false, errorFormulario = "")
    }

    fun nombre(valor: String) {
        estado = estado.copy(nombre = valor.take(120), errorFormulario = "")
    }

    fun telefono(valor: String) {
        estado = estado.copy(telefono = valor.take(32), errorFormulario = "")
    }

    fun correo(valor: String) {
        estado = estado.copy(correo = valor.take(254), errorFormulario = "")
    }

    fun notas(valor: String) {
        estado = estado.copy(notas = valor.take(200))
    }

    fun guardarCliente() {
        try {
            val cliente = session.modificar("Cliente registrado") {
                it.registrarCliente(estado.nombre, estado.telefono, estado.correo)
            }
            if (estado.destino == 2) elegirCliente(cliente)
            cerrarFormulario()
            estado = estado.copy(aviso = "Cliente registrado correctamente.")
        } catch (error: IllegalArgumentException) {
            estado = estado.copy(errorFormulario = error.message ?: "Datos inválidos.")
        } catch (error: IllegalStateException) {
            estado = estado.copy(errorFormulario = error.message ?: "No fue posible registrar el cliente.")
        }
    }

    fun confirmar() {
        if (estado.destino != 3 || estado.carrito.isEmpty()) return
        try {
            val cliente = requireNotNull(estado.cliente) { "Selecciona un cliente." }
            val pedido = session.modificar("Pedido confirmado") {
                it.confirmar(cliente, estado.carrito, estado.fecha, estado.notas)
            }
            numeroActual = pedido.numero
            estado = estado.copy(carrito = emptyList(), cliente = null, notas = "", destino = 4, aviso = "")
            actualizar()
        } catch (error: IllegalArgumentException) {
            estado = estado.copy(aviso = error.message ?: "No fue posible confirmar el pedido.")
        } catch (error: IllegalStateException) {
            estado = estado.copy(aviso = error.message ?: "No fue posible confirmar el pedido.")
        }
    }

    fun cantidad(ingrediente: String, texto: String) {
        if (texto.length > 5 || texto.any { !it.isDigit() }) return
        val valida = texto.toIntOrNull()?.let { it in 1..10000 } == true
        estado = estado.copy(
            cantidades = estado.cantidades + (ingrediente to texto),
            reposicionValida = estado.reposicionValida + (ingrediente to valida)
        )
    }

    fun reponer(ingrediente: String) {
        try {
            val unidades = session.modificar("Inventario actualizado") {
                it.reponer(ingrediente, estado.cantidades[ingrediente].orEmpty())
            }
            estado = estado.copy(
                cantidades = estado.cantidades - ingrediente,
                reposicionValida = estado.reposicionValida - ingrediente,
                aviso = "Se agregaron $unidades unidades de $ingrediente."
            )
            actualizar()
        } catch (error: IllegalArgumentException) {
            estado = estado.copy(aviso = error.message ?: "Cantidad inválida.")
        } catch (error: IllegalStateException) {
            estado = estado.copy(aviso = error.message ?: "No fue posible actualizar el inventario.")
        }
    }

    fun nuevoPedido() {
        numeroActual = null
        estado = RegistroEstado(destino = 1)
        actualizar()
    }
}
