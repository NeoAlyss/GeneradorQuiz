// Los onClick del XML exigen recibir "view" aunque no se use
@file:Suppress("UNUSED_PARAMETER")

package com.example.generadorquiz

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AgregarActivity : AppCompatActivity() {

    // Máximo de preguntas por quiz (por ahora)
    val maxPreguntas = 20

    // Campos del formulario
    lateinit var edtNombre: EditText
    lateinit var edtDescripcion: EditText
    lateinit var edtCantidad: EditText
    lateinit var spCategoria: Spinner
    lateinit var contenedorPreguntas: LinearLayout   // aquí se agregan los bloques de preguntas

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
        contenedorPreguntas = findViewById(R.id.contenedorPreguntas)

        // Cada vez que cambia el número (con −/+ o escrito a mano), se ajustan los bloques
        edtCantidad.doAfterTextChanged { ajustarPreguntas() }
        ajustarPreguntas()
    }

    // Deja tantos bloques de pregunta como diga el número (de 0 a 20)
    fun ajustarPreguntas() {
        val cantidad = (edtCantidad.text.toString().toIntOrNull() ?: 0).coerceIn(0, maxPreguntas)

        // Si faltan, se agregan al final
        while (contenedorPreguntas.childCount < cantidad) {
            agregarBloque(contenedorPreguntas.childCount + 1)
        }
        // Si sobran, se quitan los últimos (los de arriba no pierden lo escrito)
        while (contenedorPreguntas.childCount > cantidad) {
            contenedorPreguntas.removeViewAt(contenedorPreguntas.childCount - 1)
        }
    }

    // Crea un bloque a partir de item_pregunta_form.xml y lo agrega al final
    fun agregarBloque(numero: Int) {
        val bloque = layoutInflater.inflate(R.layout.item_pregunta_form, contenedorPreguntas, false)

        bloque.findViewById<EditText>(R.id.edtPreguntaForm).hint =
            getString(R.string.edtPreguntaHint, numero)

        // Solo un círculo marcado por pregunta: la respuesta correcta
        val radios = radiosDe(bloque)
        for (radio in radios) {
            radio.setOnClickListener {
                for (otro in radios) {
                    otro.isChecked = (otro == radio)
                }
            }
        }

        contenedorPreguntas.addView(bloque)
    }

    // Los 3 círculos de un bloque
    fun radiosDe(bloque: View): List<RadioButton> {
        return listOf(
            bloque.findViewById(R.id.rbOpcion1),
            bloque.findViewById(R.id.rbOpcion2),
            bloque.findViewById(R.id.rbOpcion3)
        )
    }

    // Los 3 campos de opción de un bloque
    fun opcionesDe(bloque: View): List<EditText> {
        return listOf(
            bloque.findViewById(R.id.edtOpcion1),
            bloque.findViewById(R.id.edtOpcion2),
            bloque.findViewById(R.id.edtOpcion3)
        )
    }

    // Botón −: resta 1, sin bajar de 1
    @SuppressLint("SetTextI18n")   // es solo un número, no un texto para traducir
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

    fun volver(view: View) {
        finish()
    }

    // Guardar: valida los campos y guarda el quiz con sus preguntas en Firestore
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

        val cantidad = edtCantidad.text.toString().toIntOrNull()
        if (cantidad == null || cantidad !in 1..maxPreguntas) {
            edtCantidad.error = getString(R.string.errCantidadInvalida)
            edtCantidad.requestFocus()
            return
        }

        // Validar y armar cada pregunta (una por bloque)
        val listaPreguntas = mutableListOf<HashMap<String, Any>>()
        for (i in 0 until contenedorPreguntas.childCount) {
            val bloque = contenedorPreguntas.getChildAt(i)

            val edtPregunta = bloque.findViewById<EditText>(R.id.edtPreguntaForm)
            val textoPregunta = edtPregunta.text.toString().trim()
            if (textoPregunta.isEmpty()) {
                edtPregunta.error = getString(R.string.errPreguntaVacia)
                edtPregunta.requestFocus()
                return
            }

            val textosOpciones = mutableListOf<String>()
            for (campo in opcionesDe(bloque)) {
                val texto = campo.text.toString().trim()
                if (texto.isEmpty()) {
                    campo.error = getString(R.string.errOpcionVacia)
                    campo.requestFocus()
                    return
                }
                textosOpciones.add(texto)
            }

            // 0, 1 o 2: la opción marcada como correcta
            val correcta = radiosDe(bloque).indexOfFirst { it.isChecked }

            listaPreguntas.add(hashMapOf(
                "pregunta" to textoPregunta,
                "opciones" to textosOpciones,
                "correcta" to correcta
            ))
        }

        val categoria = spCategoria.selectedItem.toString()
        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        val datos = hashMapOf(
            "titulo" to titulo,
            "descripcion" to descripcion,
            "categoria" to categoria,
            "preguntas" to cantidad,
            "listaPreguntas" to listaPreguntas,
            "vecesJugado" to 0
        )

        // Evita guardar dos veces mientras Firestore responde
        view.isEnabled = false

        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .add(datos)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msgQuizCreado, categoria, titulo), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    view.isEnabled = true
                    Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                }
            }
    }
}
