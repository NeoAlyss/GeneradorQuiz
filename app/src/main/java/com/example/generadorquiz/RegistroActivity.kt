package com.example.generadorquiz

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Patterns
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    // Campos del Registro
    lateinit var edtNombre: EditText
    lateinit var edtCorreo: EditText
    lateinit var edtClave: EditText
    lateinit var edtRepetirClave: EditText
    lateinit var rgUso: RadioGroup

    lateinit var auth: FirebaseAuth
    lateinit var chkTerminos: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Traer los campos del layout
        edtNombre = findViewById(R.id.edtNombreRegistro)
        edtCorreo = findViewById(R.id.edtCorreoRegistro)
        edtClave = findViewById(R.id.edtContrasenaRegistro)
        edtRepetirClave = findViewById(R.id.edtRepetirContrasenaRegistro)
        rgUso = findViewById(R.id.rgUsoRegistro)
        chkTerminos = findViewById(R.id.chkTerminosRegistro)
        auth = FirebaseAuth.getInstance()
    }

    // Crear cuenta: valida los campos, lee la opción del RadioGroup y vuelve al Login
    fun crearCuenta(view: View) {
        val nombre = edtNombre.text.toString().trim()
        val correo = edtCorreo.text.toString().trim()
        val clave = edtClave.text.toString()
        val repetirClave = edtRepetirClave.text.toString()

        if (nombre.isEmpty()) {
            edtNombre.error = getString(R.string.errNombreVacio)
            edtNombre.requestFocus()
            return
        }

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

        if (clave != repetirClave) {
            edtRepetirClave.error = getString(R.string.errClavesDistintas)
            edtRepetirClave.requestFocus()
            return
        }

        if (!chkTerminos.isChecked) {
            Toast.makeText(this, getString(R.string.errTerminos), Toast.LENGTH_SHORT).show()
            return
        }

        val opcion = findViewById<RadioButton>(rgUso.checkedRadioButtonId).text.toString()

        // Crear la cuenta en Firebase (solo llega aquí si todo pasó las validaciones)
        auth.createUserWithEmailAndPassword(correo, clave)
            .addOnCompleteListener { tarea ->
                if (tarea.isSuccessful) {
                    // Firebase deja la sesión abierta al crear la cuenta: la cerramos
                    auth.signOut()
                    Toast.makeText(
                        this,
                        getString(R.string.msgRegistroOk, nombre, opcion),
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else if (tarea.exception is FirebaseAuthUserCollisionException) {
                    // El correo ya existe en Firebase
                    edtCorreo.error = getString(R.string.errCorreoExiste)
                    edtCorreo.requestFocus()
                } else {
                    // Otro problema (por ejemplo, sin internet)
                    Toast.makeText(this, getString(R.string.errRegistroFirebase), Toast.LENGTH_LONG)
                        .show()
                }
            }
    }

    // Texto "¿Ya tienes cuenta? Ingresa.": vuelve al Login
    fun volverAlLogin(view: View) {
        finish()
    }
}
