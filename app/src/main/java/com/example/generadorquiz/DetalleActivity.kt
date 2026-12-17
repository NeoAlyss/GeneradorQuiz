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
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetalleActivity : AppCompatActivity() {
    var idQuiz = ""   // el ID del documento que mandó la Lista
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
        idQuiz = intent.getStringExtra("id") ?: ""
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

    // Eliminar: borra este quiz en Firestore y vuelve a la Lista
    fun eliminarQuiz(view: View) {
        view.isEnabled = false
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .document(idQuiz)
            .delete()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msgQuizEliminado), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    view.isEnabled = true
                    Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                }
            }
    }
}
