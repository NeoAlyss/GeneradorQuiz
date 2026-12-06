package com.example.generadorquiz

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Patterns
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    // Campos del Login
    lateinit var edtCorreo: EditText
    lateinit var edtClave: EditText

    lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Traer los campos del layout
        edtCorreo = findViewById(R.id.edtCorreoLogin)
        edtClave = findViewById(R.id.edtClaveLogin)
        auth = FirebaseAuth.getInstance()
        // Si ya hay una sesión abierta, ir directo al Menú
        if (auth.currentUser != null) {
            startActivity(Intent(this, MenuActivity::class.java))
            finish()
        }
    }

    // Ingresar: valida los campos y revisa la cuenta en Firebase
    fun ingresar(view: View) {
        val correo = edtCorreo.text.toString().trim()
        val clave = edtClave.text.toString()

        if (correo.isEmpty()) {
            edtCorreo.error = getString(R.string.errCorreoVacio)
            edtCorreo.requestFocus()
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            edtCorreo.error = getString(R.string.errCorreoInvalido)
            edtCorreo.requestFocus()
            return
        }

        if (clave.length < 6) {
            edtClave.error = getString(R.string.errClaveCorta)
            edtClave.requestFocus()
            return
        }

// Revisar la cuenta en Firebase (solo llega aquí si pasó las validaciones)
        auth.signInWithEmailAndPassword(correo, clave)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    Toast.makeText(
                        this,
                        getString(R.string.msgBienvenida, correo),
                        Toast.LENGTH_SHORT
                    ).show()
                    startActivity(Intent(this, MenuActivity::class.java))
                    finish() // cierra el Login para que el botón atrás no vuelva a él
                } else {
                    // Clave incorrecta, cuenta que no existe o sin internet
                    Toast.makeText(this, getString(R.string.errLoginFirebase), Toast.LENGTH_LONG)
                        .show()
                }
            }
    }

    // Texto "¿No tienes cuenta? Regístrate": abre el Registro
    fun irARegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }
}

