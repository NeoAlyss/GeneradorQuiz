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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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

    // Guardar: valida los campos y guarda el quiz en Firestore
    fun guardarQuiz(view: View) {
        val titulo = edtNombre.text.toString().trim()
        if (titulo.isEmpty()) {
            edtNombre.error = getString(R.string.errNombreQuizVacio)
            edtNombre.requestFocus()
            return
        }

        val descripcion = edtDescripcion.text.toString().trim()
        if (descripcion.isEmpty()) {
            edtDescripcion.error = getString(R.string.errDescripcionVacia)
            edtDescripcion.requestFocus()
            return
        }

        val preguntas = edtCantidad.text.toString().toIntOrNull()
        if (preguntas == null || preguntas < 1) {
            edtCantidad.error = getString(R.string.errCantidadInvalida)
            edtCantidad.requestFocus()
            return
        }

        val categoria = spCategoria.selectedItem.toString()
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        val datos = hashMapOf(
            "titulo" to titulo,
            "descripcion" to descripcion,
            "categoria" to categoria,
            "preguntas" to preguntas,
            "vecesJugado" to 0
        )

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .add(datos)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msgQuizCreado, categoria, titulo), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                }
            }
    }
}
