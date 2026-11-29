package cl.inacap.homeguard

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ConfiguracionActivity : AppCompatActivity() {

    private lateinit var rangoRef: DatabaseReference
    private var rangoListener: ValueEventListener? = null

    private lateinit var tvRangoActual: TextView
    private lateinit var etNuevoRango: EditText
    private lateinit var btnGuardarRango: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar que el usuario tenga una sesión activa
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_configuracion)

        // Conectar controles del XML
        tvRangoActual = findViewById(R.id.tvRangoActual)
        etNuevoRango = findViewById(R.id.etNuevoRango)
        btnGuardarRango = findViewById(R.id.btnGuardarRango)

        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // Referencia a Firebase Realtime Database
        val firebase = FirebaseDatabase.getInstance(
            "https://inacapesp32-default-rtdb.firebaseio.com/"
        )

        rangoRef = firebase.getReference("ESP32")
            .child("rango_activacion")

        // Guardar nueva distancia
        btnGuardarRango.setOnClickListener {

            val nuevoRango = etNuevoRango.text
                .toString()
                .toIntOrNull()

            if (nuevoRango == null || nuevoRango !in 20..400) {
                etNuevoRango.error =
                    "Ingresa una distancia entre 20 y 400 cm"
                return@setOnClickListener
            }

            btnGuardarRango.isEnabled = false

            rangoRef.setValue(nuevoRango)
                .addOnSuccessListener {

                    btnGuardarRango.isEnabled = true

                    Toast.makeText(
                        this,
                        "Rango actualizado a $nuevoRango cm",
                        Toast.LENGTH_SHORT
                    ).show()

                    etNuevoRango.text.clear()
                }
                .addOnFailureListener { error ->

                    btnGuardarRango.isEnabled = true

                    Toast.makeText(
                        this,
                        "Error al guardar: ${error.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        // Regresar al panel principal
        btnVolver.setOnClickListener {
            finish()
        }
    }

    override fun onStart() {
        super.onStart()

        if (!::rangoRef.isInitialized) return

        rangoListener = object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val rango = (snapshot.value as? Number)?.toInt()

                tvRangoActual.text = if (rango != null) {
                    "Rango actual: $rango cm"
                } else {
                    "Rango actual: sin datos"
                }
            }

            override fun onCancelled(error: DatabaseError) {
                tvRangoActual.text = "Error al consultar el rango"

                Toast.makeText(
                    this@ConfiguracionActivity,
                    "Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        rangoRef.addValueEventListener(rangoListener!!)
    }

    override fun onStop() {
        super.onStop()

        rangoListener?.let {
            rangoRef.removeEventListener(it)
        }

        rangoListener = null
    }
}
