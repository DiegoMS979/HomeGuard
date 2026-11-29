
package cl.inacap.homeguard

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class HomeGuardMessagingService : FirebaseMessagingService() {

    private val canalId = "alertas_homeguard"

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val titulo = message.notification?.title
            ?: message.data["title"]
            ?: "HomeGuard - Alerta de seguridad"

        val contenido = message.notification?.body
            ?: message.data["body"]
            ?: "Se ha detectado una alerta en tu hogar."

        // Mostrar diagnóstico en Logcat
        Log.d("HomeGuardFCM", "MENSAJE FCM RECIBIDO")
        Log.d("HomeGuardFCM", "Título: $titulo")
        Log.d("HomeGuardFCM", "Mensaje: $contenido")

        // Ahora también mostramos una notificación
        mostrarNotificacion(titulo, contenido)
    }

    @SuppressLint("MissingPermission")
    private fun mostrarNotificacion(
        titulo: String,
        contenido: String
    ) {

        // Verificar permiso de notificaciones
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(
                "HomeGuardFCM",
                "No hay permiso para mostrar notificaciones"
            )
            return
        }

        // Crear canal para Android 8 o superior
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                canalId,
                "Alertas de seguridad HomeGuard",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de seguridad del hogar"
                enableVibration(true)
            }

            val manager = getSystemService(
                NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(canal)
        }

        // Abrir HomeGuard al tocar la notificación
        val intent = Intent(
            this,
            PanelActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // Construir la notificación
        val notificacion = NotificationCompat.Builder(
            this,
            canalId
        )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(titulo)
            .setContentText(contenido)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(contenido)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Mostrar la notificación en Android
        NotificationManagerCompat.from(this).notify(
            System.currentTimeMillis().toInt(),
            notificacion
        )

        Log.d(
            "HomeGuardFCM",
            "Notificación enviada al sistema Android"
        )
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.d(
            "HomeGuardFCM",
            "Token FCM generado o renovado"
        )
    }
}
