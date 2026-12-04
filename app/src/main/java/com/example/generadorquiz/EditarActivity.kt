package com.example.generadorquiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class EditarActivity : AppCompatActivity() {

    // Campos del formulario
    lateinit var edtNombre: EditText
    lateinit var edtDescripcion: EditText
    lateinit var edtCantidad: EditText
    lateinit var preguntas: List<EditText>   // las 4 preguntas
    lateinit var opciones: List<EditText>    // las 12 opciones (3 por pregunta)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_editar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Traer los campos del layout
        edtNombre = findViewById(R.id.edtEditarNombreQuiz)
        edtDescripcion = findViewById(R.id.edtEditarDescripcionQuiz)
        edtCantidad = findViewById(R.id.edtCantPreguntasEditar)

        preguntas = listOf(
            findViewById(R.id.edtEditarPregunta1),
            findViewById(R.id.edtEditarPregunta2),
            findViewById(R.id.edtEditarPregunta3),
            findViewById(R.id.edtEditarPregunta4)
        )

        opciones = listOf(
            findViewById(R.id.edtEditarP1Op1),
            findViewById(R.id.edtEditarP1Op2),
            findViewById(R.id.edtEditarP1Op3),
            findViewById(R.id.edtEditarP2Op1),
            findViewById(R.id.edtEditarP2Op2),
            findViewById(R.id.edtEditarP2Op3),
            findViewById(R.id.edtEditarP3Op1),
            findViewById(R.id.edtEditarP3Op2),
            findViewById(R.id.edtEditarP3Op3),
            findViewById(R.id.edtEditarP4Op1),
            findViewById(R.id.edtEditarP4Op2),
            findViewById(R.id.edtEditarP4Op3)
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

    // Guardar cambios: por ahora vuelve (validación en el commit 4)
    fun guardarCambios(view: View) {
        finish()
    }
}
