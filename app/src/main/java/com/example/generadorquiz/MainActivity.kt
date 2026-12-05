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

class MainActivity : AppCompatActivity() {

    // Campos del Login
    lateinit var edtCorreo: EditText
    lateinit var edtClave: EditText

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
    }

    // Ingresar: por ahora abre el Menú sin validar (la validación es el commit 3)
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

        startActivity(Intent(this, ListaActivity::class.java))
        finish()
    }

    // Texto "¿No tienes cuenta? Regístrate": abre el Registro
    fun irARegistro(view: View) {
        startActivity(Intent(this, RegistroActivity::class.java))
    }
}
