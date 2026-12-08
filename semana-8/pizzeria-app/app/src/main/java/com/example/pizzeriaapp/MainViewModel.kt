package com.example.pizzeriaapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.domain.EstadoPedido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Tablero(
    val activos: Int = 0,
    val entregados: Int = 0,
    val clientes: Int = 0,
    val pedidos: Int = 0,
    val stockBajo: Int = 0,
    val ultimoCliente: String = "",
    val cargando: Boolean = true,
    val error: String? = null
)

class MainViewModel(private val session: PizzeriaSession) : ViewModel() {
    private val _tablero = MutableStateFlow(Tablero())
    val tablero = _tablero.asStateFlow()

    init {
        viewModelScope.launch {
            session.cambios.collect {
                val repo = session.repositorio
                val pedidos = repo.obtenerPedidos()
                _tablero.value = Tablero(
                    activos = pedidos.count {
                        it.estado != EstadoPedido.ENTREGADO && it.estado != EstadoPedido.CANCELADO
                    },
                    entregados = pedidos.count { it.estado == EstadoPedido.ENTREGADO },
                    clientes = repo.totalClientes(),
                    pedidos = repo.totalPedidos(),
                    stockBajo = session.operaciones.stock().count { it.value <= UMBRAL_STOCK },
                    ultimoCliente = repo.ultimoClienteRegistrado(),
                    cargando = false,
                    error = session.errorLectura
                )
            }
        }
    }

    fun actualizar() {
        _tablero.value = _tablero.value.copy(cargando = true)
        session.recargar()
        session.actualizar("Resumen actualizado")
    }
}

internal const val UMBRAL_STOCK = 2
