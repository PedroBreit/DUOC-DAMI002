package com.example.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.util.Log

class ConexionReceiver : BroadcastReceiver() {
    private var redAnterior: android.net.Network? = null

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != WifiManager.NETWORK_STATE_CHANGED_ACTION) return
        val manager = context.getSystemService(ConnectivityManager::class.java)
        val red = manager.activeNetwork
        val wifi = manager.getNetworkCapabilities(red)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        if (wifi && red != redAnterior) {
            val app = context.applicationContext as PizzeriaApplication
            app.contentResolver.notifyChange(PedidosProvider.CONTENT_URI, null)
            app.session.actualizar("Pedidos disponibles por Wi-Fi")
            Log.i("PizzeriaReceiver", "Wi-Fi conectada: se notificó el cambio al listado local.")
        }
        redAnterior = red.takeIf { wifi }
    }
}
