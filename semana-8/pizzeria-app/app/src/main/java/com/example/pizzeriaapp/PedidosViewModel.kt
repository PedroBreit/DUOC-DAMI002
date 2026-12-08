package com.example.pizzeriaapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.domain.EstadoPedido
import com.example.pizzeriaapp.domain.Pedido
import com.example.pizzeriaapp.logic.RepartidorInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PedidoFila(
    val numero: Int,
    val cliente: String,
    val fecha: String,
    val estado: EstadoPedido,
    val total: Int,
    val productos: String,
    val repartidor: String?,
    val notas: String?,
    val resumen: String
)

data class OperacionUi(
    val pedidos: List<PedidoFila> = emptyList(),
    val repartidores: List<RepartidorInfo> = emptyList(),
    val mensaje: String? = null
)

class PedidosViewModel(
    private val session: PizzeriaSession,
    private val notificar: (Int, EstadoPedido) -> Unit
) : ViewModel() {
    private val _ui = MutableStateFlow(OperacionUi())
    val ui = _ui.asStateFlow()

    init {
        refrescar()
        viewModelScope.launch { session.cambios.collect { refrescar() } }
    }

    fun avanzar(numero: Int, esperado: EstadoPedido) = cambiar(numero, esperado, false)

    fun cancelar(numero: Int, esperado: EstadoPedido) = cambiar(numero, esperado, true)

    fun registrarRepartidor(nombre: String, telefono: String, distancia: Double): String? = try {
        session.modificar("Repartidor registrado") { it.registrarRepartidor(nombre, telefono, distancia) }
        refrescar("Repartidor registrado.")
        null
    } catch (error: IllegalArgumentException) {
        error.message ?: "Datos inválidos."
    } catch (error: IllegalStateException) {
        error.message ?: "No fue posible registrar el repartidor."
    }

    fun consumirMensaje() {
        _ui.value = _ui.value.copy(mensaje = null)
    }

    private fun cambiar(numero: Int, esperado: EstadoPedido, cancelar: Boolean) {
        try {
            val pedido = requireNotNull(session.pedido(numero)) { "El pedido no existe." }
            require(pedido.estado == esperado) { "El pedido ya cambió de estado." }
            val mensaje = session.modificar("Pedido #$numero actualizado") { operaciones ->
                when {
                    cancelar -> {
                        operaciones.cancelar(pedido)
                        "Pedido #$numero cancelado."
                    }
                    esperado == EstadoPedido.EN_PREPARACION -> {
                        operaciones.marcarListo(pedido)
                        "Pedido #$numero listo para despacho."
                    }
                    esperado == EstadoPedido.LISTO -> "Pedido asignado a ${operaciones.asignar(pedido)}."
                    esperado == EstadoPedido.EN_CAMINO -> "Pedido entregado. ${operaciones.entregar(pedido)} quedó disponible."
                    else -> error("El pedido ya está cerrado.")
                }
            }
            if (pedido.estado == EstadoPedido.EN_CAMINO || pedido.estado == EstadoPedido.ENTREGADO) {
                try {
                    notificar(numero, pedido.estado)
                } catch (error: IllegalStateException) {
                    Log.w("PizzaApp", "Android no permitió iniciar el servicio", error)
                    refrescar("$mensaje No se pudo iniciar el aviso.")
                    return
                } catch (error: SecurityException) {
                    Log.w("PizzaApp", "Permiso insuficiente para el servicio", error)
                    refrescar("$mensaje No se pudo iniciar el aviso.")
                    return
                }
            }
            refrescar(mensaje)
        } catch (error: IllegalArgumentException) {
            refrescar(error.message ?: "Operación inválida.")
        } catch (error: IllegalStateException) {
            refrescar(error.message ?: "No se pudo actualizar el pedido.")
        }
    }

    private fun refrescar(mensaje: String? = _ui.value.mensaje) {
        val repartidores = session.operaciones.repartidoresActuales()
        val porPedido = repartidores.associateBy { it.numeroPedido }
        val pedidos = session.repositorio.obtenerPedidos().sortedByDescending(Pedido::numero).map { pedido ->
            PedidoFila(
                pedido.numero, pedido.cliente.nombre, pedido.fecha.toString(), pedido.estado,
                pedido.calcularTotal().total,
                pedido.productos.groupingBy { it.nombre }.eachCount().entries.joinToString(" · ") {
                    "${it.value} × ${it.key}"
                },
                porPedido[pedido.numero]?.nombre,
                pedido.notas,
                pedido.resumen()
            )
        }
        _ui.value = OperacionUi(pedidos, repartidores, mensaje)
    }
}
