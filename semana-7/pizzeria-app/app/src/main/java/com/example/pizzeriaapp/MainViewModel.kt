package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.logic.ResumenPizzeria
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(private val session: PizzeriaSession) : ViewModel() {
    private val _resumen = MutableLiveData(ResumenPizzeria())
    val resumen: LiveData<ResumenPizzeria> = _resumen
    private val _cargando = MutableLiveData(true)
    val cargando: LiveData<Boolean> = _cargando
    private val _mensajeCarga = MutableLiveData("Cargando datos iniciales...")
    val mensajeCarga: LiveData<String> = _mensajeCarga
    private val _errorCarga = MutableLiveData("")
    val errorCarga: LiveData<String> = _errorCarga

    init {
        viewModelScope.launch {
            session.cambios.collectLatest { solicitud ->
                _cargando.value = true
                _mensajeCarga.value = solicitud.mensaje
                _errorCarga.value = ""
                try {
                    delay(1200) // Preserve the demonstration of progress from week 6.
                    _resumen.value = session.repositorio.obtenerResumen()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _errorCarga.value = "No fue posible cargar los datos."
                } finally {
                    if (session.cambios.value.revision == solicitud.revision) {
                        _cargando.value = false
                    }
                }
            }
        }
    }

    fun generarResumen() = session.actualizar("Generando resumen...")
}
