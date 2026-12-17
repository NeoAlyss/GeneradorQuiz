// Los onClick del XML exigen recibir "view" aunque no se use
@file:Suppress("UNUSED_PARAMETER")

package com.example.generadorquiz

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View
import android.widget.TextView

class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Recibir los datos que mandó la Lista
        val titulo = intent.getStringExtra("titulo")
        val categoria = intent.getStringExtra("categoria")
        val preguntas = intent.getLongExtra("preguntas", 0L)
        val vecesJugado = intent.getLongExtra("vecesJugado", 0L)

        // Mostrarlos en pantalla
        findViewById<TextView>(R.id.txtNombreQuizDetalle).text = titulo
        findViewById<TextView>(R.id.txtCategoriaDetalle).text = categoria
        findViewById<TextView>(R.id.txtPreguntasDetalle).text = preguntas.toString()
        findViewById<TextView>(R.id.txtVecesJugadoDetalle).text = vecesJugado.toString()
    }

    fun volver(view: View) {
        finish()
    }

    fun abrirEditar(view: View) {
        startActivity(Intent(this, EditarActivity::class.java))
    }
}
