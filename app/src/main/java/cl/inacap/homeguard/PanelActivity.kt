package cl.inacap.homeguard

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging


class PanelActivity : AppCompatActivity() {

    private lateinit var database: DatabaseReference
    private var listener: ValueEventListener? = null

    private lateinit var tvEstado: TextView
    private lateinit var tvDistancia: TextView
    private lateinit var tvRango: TextView
    private lateinit var tvBuzzer: TextView
    private lateinit var btnSilenciar: Button

    private var silenciadoActual = true

    // Detectar cambios reales de false a true
    private var estadoAlarmaAnterior: Boolean? = null

    private val canalId = "alertas_homeguard"

    // Solicitud de permiso para Android 13 o superior
    private val solicitarPermiso = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->

        if (!concedido) {
            Toast.makeText(
                this,
                "Las notificaciones están desactivadas",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar sesión
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_panel)

        // Elementos del panel
        tvEstado = findViewById(R.id.tvEstado)
        tvDistancia = findViewById(R.id.tvDistancia)
        tvRango = findViewById(R.id.tvRango)
        tvBuzzer = findViewById(R.id.tvBuzzer)

        btnSilenciar = findViewById(R.id.btnSilenciar)

        val btnConfiguracion =
            findViewById<Button>(R.id.btnConfiguracion)

        val btnHistorial =
            findViewById<Button>(R.id.btnHistorial)

        val btnCerrarSesion =
            findViewById<Button>(R.id.btnCerrarSesion)

        // Preparar notificaciones
        crearCanalNotificaciones()
        solicitarPermisoNotificaciones()

        // Obtener el token de Firebase Cloud Messaging
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {
                    Log.e(
                        "HomeGuardFCM",
                        "Error al obtener el token FCM",
                        task.exception
                    )
                    return@addOnCompleteListener
                }

                val token = task.result

                Log.d(
                    "HomeGuardFCM",
                    "TOKEN_FCM: $token"
                )
            }


        // Conexión con Firebase
        database = FirebaseDatabase.getInstance(
            "https://inacapesp32-default-rtdb.firebaseio.com/"
        ).getReference("ESP32")

        btnSilenciar.isEnabled = false

        // Control del buzzer
        btnSilenciar.setOnClickListener {

            val nuevoValor = !silenciadoActual
            btnSilenciar.isEnabled = false

            database.child("silenciar")
                .setValue(nuevoValor)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Configuración enviada a Firebase",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener { error ->
                    btnSilenciar.isEnabled = true

                    Toast.makeText(
                        this,
                        "Error: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        // Abrir configuración de rango
        btnConfiguracion.setOnClickListener {
            startActivity(
                Intent(this, ConfiguracionActivity::class.java)
            )
        }

        // Abrir historial
        btnHistorial.setOnClickListener {
            startActivity(
                Intent(this, HistorialActivity::class.java)
            )
        }

        // Cerrar sesión
        btnCerrarSesion.setOnClickListener {
            FirebaseAuth.getInstance().signOut()

            startActivity(
                Intent(this, MainActivity::class.java)
            )
            finish()
        }
    }

    override fun onStart() {
        super.onStart()

        if (!::database.isInitialized) return

        listener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val distancia = (
                        snapshot.child("distancia_actual").value
                                as? Number
                        )?.toInt()

                val rango = (
                        snapshot.child("rango_activacion").value
                                as? Number
                        )?.toInt()

                val alarmaActiva = snapshot
                    .child("alarma_activa")
                    .getValue(Boolean::class.java)

                val silenciar = snapshot
                    .child("silenciar")
                    .getValue(Boolean::class.java)

                // Detectar nueva activación de alarma
                if (
                    estadoAlarmaAnterior == false &&
                    alarmaActiva == true
                ) {
                    mostrarNotificacionAlarma(distancia)
                }

                estadoAlarmaAnterior = alarmaActiva

                // Actualizar estado del sistema
                tvEstado.text = when (alarmaActiva) {
                    true -> "Estado: ALERTA ACTIVA"
                    false -> "Estado: Monitoreando"
                    null -> "Estado: sin datos"
                }

                tvDistancia.text =
                    "Distancia actual: ${distancia ?: "--"} cm"

                tvRango.text =
                    "Rango de activación: ${rango ?: "--"} cm"

                // Estado del buzzer
                tvBuzzer.text = when (silenciar) {
                    true -> "Buzzer: silenciado"
                    false -> "Buzzer: sonido habilitado"
                    null -> "Buzzer: sin datos"
                }

                if (silenciar != null) {
                    silenciadoActual = silenciar

                    btnSilenciar.text = if (silenciar) {
                        "HABILITAR SONIDO"
                    } else {
                        "SILENCIAR ALARMA"
                    }

                    btnSilenciar.isEnabled = true
                } else {
                    btnSilenciar.isEnabled = false
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvEstado.text = "Estado: error de conexión"
                btnSilenciar.isEnabled = false

                Toast.makeText(
                    this@PanelActivity,
                    "Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        database.addValueEventListener(listener!!)
    }

    override fun onStop() {
        super.onStop()

        listener?.let {
            database.removeEventListener(it)
        }

        listener = null
    }

    // Crear canal para Android 8 o superior
    private fun crearCanalNotificaciones() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val canal = NotificationChannel(
                canalId,
                "Alertas de seguridad HomeGuard",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description =
                    "Avisos cuando se activa la alarma doméstica"
            }

            val manager = getSystemService(
                NOTIFICATION_SERVICE
            ) as NotificationManager

            manager.createNotificationChannel(canal)
        }
    }

    // Solicitar autorización al usuario
    private fun solicitarPermisoNotificaciones() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                solicitarPermiso.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }

    // Mostrar notificación local de seguridad
    @SuppressLint("MissingPermission")
    private fun mostrarNotificacionAlarma(distancia: Int?) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        val mensaje = if (distancia != null) {
            "Alarma activada. Objeto detectado a $distancia cm."
        } else {
            "Se ha activado la alarma de tu hogar."
        }

        val notificacion = NotificationCompat.Builder(
            this,
            canalId
        )
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("HomeGuard - Alerta de seguridad")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(this)
            .notify(1001, notificacion)
    }
}
