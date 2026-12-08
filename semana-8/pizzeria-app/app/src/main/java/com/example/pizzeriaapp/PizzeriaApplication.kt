package com.example.pizzeriaapp

import android.app.Application
import android.content.IntentFilter
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.logic.CatalogoLocal
import com.example.pizzeriaapp.logic.CatalogoRepository

class PizzeriaApplication : Application() {
    internal val storage by lazy { PizzeriaStorage(this) }
    val session by lazy { PizzeriaSession.persistente(this, storage) }
    val preferencias by lazy { PreferenciasVisuales(this) }
    val factory: ViewModelProvider.Factory by lazy {
        PizzeriaViewModelFactory(session, CatalogoLocal(), this)
    }

    override fun onCreate() {
        super.onCreate()
        ContextCompat.registerReceiver(
            this, ConexionReceiver(), IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION),
            ContextCompat.RECEIVER_EXPORTED
        )
    }
}

class PizzeriaViewModelFactory(
    private val session: PizzeriaSession,
    private val catalogo: CatalogoRepository,
    private val app: PizzeriaApplication
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        MainViewModel::class.java -> MainViewModel(session)
        RegistroViewModel::class.java -> RegistroViewModel(session, catalogo)
        ConsultaViewModel::class.java -> ConsultaViewModel(catalogo)
        PedidosViewModel::class.java -> PedidosViewModel(session) { numero, estado ->
            PedidoNotificationService.notificar(app, numero, estado)
        }
        else -> throw IllegalArgumentException("ViewModel no reconocido: ${modelClass.name}")
    } as T
}
