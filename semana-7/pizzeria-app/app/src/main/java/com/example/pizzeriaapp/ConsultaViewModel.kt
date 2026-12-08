package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pizzeriaapp.domain.Producto
import com.example.pizzeriaapp.logic.CatalogoRepository

class ConsultaViewModel(private val repositorio: CatalogoRepository) : ViewModel() {
    private val _productos = MutableLiveData(repositorio.obtenerProductos())
    val productos: LiveData<List<Producto>> = _productos

    fun cargarProductos() {
        _productos.value = repositorio.obtenerProductos()
    }
}
