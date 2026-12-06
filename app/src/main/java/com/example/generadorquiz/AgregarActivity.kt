package com.example.generadorquiz

import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Spinner
import android.widget.Toast

class AgregarActivity : AppCompatActivity() {

    // Campos del formulario
    lateinit var edtNombre: EditText
    lateinit var edtDescripcion: EditText
    lateinit var edtCantidad: EditText
    lateinit var preguntas: List<EditText>   // las 4 preguntas
    lateinit var opciones: List<EditText>    // las 12 opciones (3 por pregunta)
    lateinit var spCategoria: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_agregar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Traer los campos del layout
        edtNombre = findViewById(R.id.edtCrearNombreQuiz)
        edtDescripcion = findViewById(R.id.edtCrearDescripcionQuiz)
        edtCantidad = findViewById(R.id.edtCantPreguntasAgregar)
        spCategoria = findViewById(R.id.spCategoriaAgregar)

        preguntas = listOf(
            findViewById(R.id.edtPregunta1),
            findViewById(R.id.edtPregunta2),
            findViewById(R.id.edtPregunta3),
            findViewById(R.id.edtPregunta4)
        )

        opciones = listOf(
            findViewById(R.id.edtP1Op1),
            findViewById(R.id.edtP1Op2),
            findViewById(R.id.edtP1Op3),
            findViewById(R.id.edtP2Op1),
            findViewById(R.id.edtP2Op2),
            findViewById(R.id.edtP2Op3),
            findViewById(R.id.edtP3Op1),
            findViewById(R.id.edtP3Op2),
            findViewById(R.id.edtP3Op3),
            findViewById(R.id.edtP4Op1),
            findViewById(R.id.edtP4Op2),
            findViewById(R.id.edtP4Op3)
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

    // Guardar: valida el nombre y muestra la categoría elegida
    fun guardarQuiz(view: View) {
        val nombre = edtNombre.text.toString().trim()

        if (nombre.isEmpty()) {
            edtNombre.error = getString(R.string.errNombreQuizVacio)
            edtNombre.requestFocus()
            return
        }

        val categoria = spCategoria.selectedItem.toString()

        Toast.makeText(this, getString(R.string.msgQuizCreado, categoria, nombre), Toast.LENGTH_LONG).show()
        finish()
    }
}
