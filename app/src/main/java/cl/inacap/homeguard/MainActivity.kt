package cl.inacap.homeguard

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import android.content.Intent

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar Firebase Authentication
        auth = FirebaseAuth.getInstance()

        // Conectar los controles del XML
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnIniciarSesion =
            findViewById<Button>(R.id.btnIniciarSesion)

        btnIniciarSesion.setOnClickListener {

            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString()

            // Validar campos vacíos
            if (correo.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(
                    this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // Desactivar botón durante la validación
            btnIniciarSesion.isEnabled = false

            // Autenticar con Firebase
            auth.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this) { task ->

                    btnIniciarSesion.isEnabled = true

                    if (task.isSuccessful) {

                        Toast.makeText(
                            this,
                            "¡Inicio de sesión exitoso!",

                            Toast.LENGTH_LONG
                        ).show()

                        val intent = Intent(this, PanelActivity::class.java)
                        startActivity(intent)
                        finish()


                        // Próximamente abriremos PanelActivity

                    } else {

                        Toast.makeText(
                            this,
                            "No se pudo iniciar sesión. Verifica tus credenciales.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}