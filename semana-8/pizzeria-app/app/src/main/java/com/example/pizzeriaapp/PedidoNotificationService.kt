package com.example.pizzeriaapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.pizzeriaapp.domain.EstadoPedido

class PedidoNotificationService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CANAL, "Estados de pedidos", NotificationManager.IMPORTANCE_DEFAULT))
            manager.createNotificationChannel(NotificationChannel(CANAL_SERVICIO, "Procesamiento de avisos", NotificationManager.IMPORTANCE_LOW))
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForeground(
            this, ID_SERVICIO, notificacion(CANAL_SERVICIO).setContentTitle("Preparando aviso del pedido").build(),
            if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE else 0
        )

        val numero = intent?.getIntExtra(PedidosActivity.EXTRA_PEDIDO, -1) ?: -1
        val estado = intent?.getStringExtra(EXTRA_ESTADO)
        val etiqueta = when (estado) {
            EstadoPedido.EN_CAMINO.name -> "Tu pedido está en camino"
            EstadoPedido.ENTREGADO.name -> "Tu pedido fue entregado"
            else -> null
        }
        if (numero > 0 && etiqueta != null &&
            (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        ) {
            val abrir = Intent(this, PedidosActivity::class.java).putExtra(PedidosActivity.EXTRA_PEDIDO, numero)
            val pendiente = PendingIntent.getActivity(this, numero, abrir, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val aviso = notificacion(CANAL).setContentTitle("Pedido #$numero")
                .setContentText(etiqueta).setContentIntent(pendiente).setAutoCancel(true).build()
            NotificationManagerCompat.from(this).notify("pedido", numero, aviso)
        }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf(startId)
        return START_NOT_STICKY
    }

    private fun notificacion(canal: String): NotificationCompat.Builder = NotificationCompat.Builder(this, canal)
        .setSmallIcon(R.drawable.ic_notificacion_pizza)
        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        .setOnlyAlertOnce(false)

    companion object {
        private const val CANAL = "pedidos_estado"
        private const val CANAL_SERVICIO = "procesar_aviso"
        private const val ID_SERVICIO = 1
        private const val EXTRA_ESTADO = "estado"

        fun tienePermiso(context: Context): Boolean =
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

        fun notificar(context: Context, numero: Int, estado: EstadoPedido) {
            if (!tienePermiso(context)) return
            val intent = Intent(context, PedidoNotificationService::class.java)
                .putExtra(PedidosActivity.EXTRA_PEDIDO, numero)
                .putExtra(EXTRA_ESTADO, estado.name)
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
