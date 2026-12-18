// Los onClick del XML exigen recibir "view" aunque no se use
@file:Suppress("UNUSED_PARAMETER")

package com.example.generadorquiz

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class IAActivity : AppCompatActivity() {

    val maxPreguntas = 20

    lateinit var edtTema: EditText
    lateinit var edtCantidad: EditText
    lateinit var txtRespuesta: TextView   // el área de respuesta

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iaactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        edtTema = findViewById(R.id.edtTemaIA)
        edtCantidad = findViewById(R.id.edtCantPreguntasIA)
        txtRespuesta = findViewById(R.id.txtRespuestaIA)
    }

    // Botón −: resta 1, sin bajar de 1
    @SuppressLint("SetTextI18n")
    fun restarPreguntas(view: View) {
        val valorActual = edtCantidad.text.toString().toIntOrNull() ?: 1
        if (valorActual > 1) {
            edtCantidad.setText((valorActual - 1).toString())
        }
    }

    // Botón +: suma 1, sin pasar del máximo
    @SuppressLint("SetTextI18n")
    fun sumarPreguntas(view: View) {
        val valorActual = edtCantidad.text.toString().toIntOrNull() ?: 0
        if (valorActual < maxPreguntas) {
            edtCantidad.setText((valorActual + 1).toString())
        }
    }

    // Generar: valida los campos y parte leyendo los quizzes
    fun generarPreguntas(view: View) {
        val tema = edtTema.text.toString().trim()
        if (tema.isEmpty()) {
            edtTema.error = getString(R.string.errTemaVacio)
            edtTema.requestFocus()
            return
        }

        val cantidad = edtCantidad.text.toString().toIntOrNull()
        if (cantidad == null || cantidad !in 1..maxPreguntas) {
            edtCantidad.error = getString(R.string.errCantidadInvalida)
            edtCantidad.requestFocus()
            return
        }

        // Mostrar el área de respuesta
        findViewById<TextView>(R.id.txtQuizSugeridoIA).visibility = View.VISIBLE
        findViewById<ScrollView>(R.id.scrollRespuestaIA).visibility = View.VISIBLE

        leerQuizzes(getString(R.string.peticionIA, tema, cantidad))
    }

    // 1) Lee los quizzes de la cuenta en Firestore y arma una línea por quiz
    fun leerQuizzes(peticion: String) {
        txtRespuesta.text = getString(R.string.txtLeyendoIA)
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .get()
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    txtRespuesta.text = getString(R.string.errIA)
                } else if (task.result.isEmpty) {
                    txtRespuesta.text = getString(R.string.txtSinQuizzesIA)
                } else {
                    val lista = StringBuilder()
                    for (doc in task.result) {
                        lista.append("- ").append(doc.getString("titulo"))
                            .append(" (").append(doc.getString("categoria")).append("): ")
                            .append(doc.getString("descripcion")).append("\n")
                    }
                    pedirRespuesta(peticion, lista.toString())
                }
            }
    }

    // 2) Le pide la respuesta a Gemini con la instrucción de strings.xml
    fun pedirRespuesta(peticion: String, lista: String) {
        txtRespuesta.text = getString(R.string.txtPensandoIA)

        lifecycleScope.launch {
            try {
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(getString(R.string.modeloGemini))
                val instruccion = getString(R.string.instruccionIA, peticion, lista)
                val respuesta = modelo.generateContent(instruccion)
                txtRespuesta.text = respuesta.text
            } catch (e: Exception) {
                txtRespuesta.text = getString(R.string.errIA)
            }
        }
    }

    fun volver(view: View) {
        finish()
    }

    fun guardarQuizIA(view: View) {
        finish()
    }
}
