package com.example.pizzeriaapp

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class ActualizacionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        val app = context.applicationContext as PizzeriaApplication
        app.session.recargar()
        app.contentResolver.notifyChange(PedidosProvider.CONTENT_URI, null)
        app.session.actualizar("Aplicación actualizada")
        Log.i("PizzeriaReceiver", "Actualización del paquete: datos locales recargados.")
    }
}
