package com.example.pizzeriaapp

import android.content.Context
import android.util.Log
import androidx.annotation.MainThread
import com.example.pizzeriaapp.domain.Pedido
import com.example.pizzeriaapp.domain.Repartidor
import com.example.pizzeriaapp.logic.OperacionesPizzeria
import com.example.pizzeriaapp.logic.PizzeriaRepository
import com.example.pizzeriaapp.logic.RepositorioPizzeria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SolicitudActualizacion(val revision: Long = 0, val mensaje: String = "Cargando operaciones…")

/** Unidad de trabajo compartida por las Activities. Se modifica en el hilo principal. */
class PizzeriaSession private constructor(
    repositorioInicial: PizzeriaRepository,
    private val storage: PizzeriaStorage?,
    private val context: Context?
) {
    constructor(repositorio: PizzeriaRepository) : this(repositorio, null, null)

    private var historicoMax = 0
    var errorLectura: String? = null
        private set
    var repositorio: PizzeriaRepository = repositorioInicial
        private set
    var operaciones = OperacionesPizzeria(repositorio)
        private set

    private val _cambios = MutableStateFlow(SolicitudActualizacion())
    val cambios = _cambios.asStateFlow()

    @MainThread
    internal fun recargar() {
        val fuente = storage ?: return
        try {
            historicoMax = fuente.historico().maxOfOrNull { it.numero } ?: 0
            restaurar(fuente.leer() ?: datosIniciales())
            errorLectura = null
        } catch (error: Exception) {
            Log.e("PizzaApp", "No se pudieron cargar los datos", error)
            errorLectura = "No fue posible leer los datos locales."
        }
    }

    @MainThread
    fun actualizar(mensaje: String) {
        _cambios.update { SolicitudActualizacion(it.revision + 1, mensaje) }
    }

    @MainThread
    fun <T> modificar(mensaje: String, accion: (OperacionesPizzeria) -> T): T {
        check(errorLectura == null) { "Los datos locales no están disponibles. Reintenta desde Inicio." }
        val resultado = accion(operaciones)
        if (storage != null) {
            try {
                storage.guardar(capturar())
            } catch (error: Exception) {
                Log.e("PizzaApp", "No se pudo guardar la operación", error)
                recargar()
                actualizar("Recargando operaciones…")
                throw IllegalStateException("No se pudo guardar el cambio. Intenta de nuevo.", error)
            }
        }
        context?.contentResolver?.notifyChange(PedidosProvider.CONTENT_URI, null)
        actualizar(mensaje)
        return resultado
    }

    fun pedido(numero: Int): Pedido? = repositorio.obtenerPedidos().firstOrNull { it.numero == numero }

    private fun capturar() = DatosPizzeria(
        repositorio.obtenerClientes(), repositorio.obtenerPedidos(), operaciones.stock(),
        operaciones.repartidoresActuales().map {
            RepartidorInfoGuardado(it.nombre, it.contacto, it.distanciaKm, it.numeroPedido)
        }
    )

    private fun restaurar(datos: DatosPizzeria) {
        val copia = RepositorioPizzeria(historicoMax)
        datos.clientes.forEach { check(copia.registrarCliente(it)) }
        datos.pedidos.forEach { check(copia.registrarPedido(it)) }
        val repartidores = datos.repartidores.map { Repartidor(it.nombre, it.contacto, it.distancia) }
        val asignaciones = datos.repartidores.mapNotNull { r -> r.pedido?.let { it to r.contacto } }.toMap()
        val operacionesRestauradas = OperacionesPizzeria(copia, datos.stock, repartidores, asignaciones)
        repositorio = copia
        operaciones = operacionesRestauradas
    }

    companion object {
        internal fun persistente(context: Context, storage: PizzeriaStorage): PizzeriaSession =
            PizzeriaSession(RepositorioPizzeria(), storage, context).apply { recargar() }
    }
}
