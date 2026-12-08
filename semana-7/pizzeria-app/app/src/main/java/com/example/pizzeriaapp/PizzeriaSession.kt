package com.example.pizzeriaapp

import com.example.pizzeriaapp.logic.PizzeriaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SolicitudActualizacion(val revision: Long = 0, val mensaje: String = "Cargando datos iniciales...")

// Shared notification channel; all accesses originate on the UI thread.
class PizzeriaSession(val repositorio: PizzeriaRepository) {
    private val _cambios = MutableStateFlow(SolicitudActualizacion())
    val cambios = _cambios.asStateFlow()

    fun actualizar(mensaje: String) {
        _cambios.update { SolicitudActualizacion(it.revision + 1, mensaje) }
    }
}
