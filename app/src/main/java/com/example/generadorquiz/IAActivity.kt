package com.example.generadorquiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class IAActivity : AppCompatActivity() {

    // Campos de la IA
    lateinit var edtTema: EditText
    lateinit var edtCantidad: EditText
    lateinit var preguntasGeneradas: List<TextView>   // el área de respuesta

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_iaactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Traer los campos del layout
        edtTema = findViewById(R.id.edtTemaIA)
        edtCantidad = findViewById(R.id.edtCantPreguntasIA)

        preguntasGeneradas = listOf(
            findViewById(R.id.txtPreguntaGenerada1),
            findViewById(R.id.txtPreguntaGenerada2),
            findViewById(R.id.txtPreguntaGenerada3),
            findViewById(R.id.txtPreguntaGenerada4)
        )
    }

    // Botón − : resta 1, sin bajar de 1
    fun restarPreguntas(view: View) {
        val valorActual = edtCantidad.text.toString().toIntOrNull() ?: 1
        if (valorActual > 1) {
            edtCantidad.setText((valorActual - 1).toString())
        }
    }

    // Botón + : suma 1
    fun sumarPreguntas(view: View) {
        val valorActual = edtCantidad.text.toString().toIntOrNull() ?: 1
        edtCantidad.setText((valorActual + 1).toString())
    }

    fun volver(view: View) {
        finish()
    }

    fun guardarQuizIA(view: View) {
        finish()
    }
}
