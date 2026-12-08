package com.example.pizzeriaapp

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.domain.Cliente
import com.example.pizzeriaapp.logic.CatalogoLocal
import com.example.pizzeriaapp.logic.CatalogoRepository
import com.example.pizzeriaapp.logic.RepositorioPizzeria

class PizzeriaApplication : Application() {
    val factory: ViewModelProvider.Factory by lazy {
        val repositorio = RepositorioPizzeria().apply {
            registrarCliente(Cliente("Ana Perez", "+56 (912) 345-6789", "ana@example.com"))
            registrarCliente(Cliente("Luis Soto", "+56 (912) 111-2222", "luis@example.com"))
        }
        PizzeriaViewModelFactory(PizzeriaSession(repositorio), CatalogoLocal())
    }
}

class PizzeriaViewModelFactory(
    private val session: PizzeriaSession,
    private val catalogo: CatalogoRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MainViewModel::class.java -> MainViewModel(session)
        RegistroViewModel::class.java -> RegistroViewModel(session, catalogo)
        ConsultaViewModel::class.java -> ConsultaViewModel(catalogo)
        else -> throw IllegalArgumentException("ViewModel no reconocido: ${modelClass.name}")
    } as T
}
