package cl.inacap.homeguard

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistorialActivity : AppCompatActivity() {

    private lateinit var eventosRef: DatabaseReference
    private var eventosListener: ValueEventListener? = null

    private lateinit var tvSinEventos: TextView
    private lateinit var contenedorEventos: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar sesión de Firebase
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_historial)

        tvSinEventos = findViewById(R.id.tvSinEventos)
        contenedorEventos = findViewById(R.id.contenedorEventos)

        val btnVolver = findViewById<Button>(
            R.id.btnVolverHistorial
        )

        btnVolver.setOnClickListener {
            finish()
        }

        // Referencia al historial en Firebase
        val firebase = FirebaseDatabase.getInstance(
            "https://inacapesp32-default-rtdb.firebaseio.com/"
        )

        eventosRef = firebase.getReference("ESP32")
            .child("registro_eventos")
    }

    override fun onStart() {
        super.onStart()

        if (!::eventosRef.isInitialized) return

        eventosListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                contenedorEventos.removeAllViews()

                // Obtener eventos válidos
                val eventos = snapshot.children.mapNotNull { registro ->

                    val distancia = (
                            registro.child("distancia").value as? Number
                            )?.toInt()

                    val timestamp = (
                            registro.child("timestamp").value as? Number
                            )?.toLong()

                    if (distancia != null && timestamp != null &&
                        timestamp > 0L) {
                        Pair(distancia, timestamp)
                    } else {
                        null
                    }
                }.sortedByDescending {
                    it.second
                }.take(50)

                if (eventos.isEmpty()) {
                    tvSinEventos.visibility = View.VISIBLE
                    tvSinEventos.text =
                        "No hay alertas registradas"
                    return
                }

                tvSinEventos.visibility = View.GONE

                val formatoFecha = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale("es", "CL")
                )

                val margen = (
                        12 * resources.displayMetrics.density
                        ).toInt()

                for ((distancia, timestamp) in eventos) {

                    val fecha = formatoFecha.format(Date(timestamp))

                    val textoEvento = TextView(this@HistorialActivity).apply {
                        text = "⚠️ Alerta de proximidad\n" +
                                "Fecha: $fecha\n" +
                                "Distancia: $distancia cm"

                        textSize = 16f
                        setTextColor(Color.parseColor("#17365D"))
                        setPadding(margen, margen, margen, margen)
                        setBackgroundColor(
                            Color.parseColor("#F4F7FB")
                        )
                    }

                    val parametros = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = margen
                    }

                    contenedorEventos.addView(
                        textoEvento,
                        parametros
                    )
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvSinEventos.visibility = View.VISIBLE
                tvSinEventos.text =
                    "No fue posible consultar el historial"

                Toast.makeText(
                    this@HistorialActivity,
                    "Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        eventosRef.addValueEventListener(eventosListener!!)
    }

    override fun onStop() {
        super.onStop()

        eventosListener?.let {
            eventosRef.removeEventListener(it)
        }

        eventosListener = null
    }
}
