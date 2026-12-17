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
import android.widget.LinearLayout
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaActivity : AppCompatActivity() {

    lateinit var rvQuizzes: RecyclerView
    var idAEliminar = ""   // el quiz que se eligió con el basurero

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Conectar el RecyclerView (los datos llegan en onResume)
        rvQuizzes = findViewById(R.id.rvQuizzesLista)
        rvQuizzes.layoutManager = LinearLayoutManager(this)
    }

    // Cada vez que la pantalla vuelve a verse, se leen los quizzes
    override fun onResume() {
        super.onResume()
        cargarQuizzes()
    }

    // Lee los quizzes de esta cuenta desde Firestore, ordenados por título
    fun cargarQuizzes() {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .orderBy("titulo")
            .get()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val quizzes = mutableListOf<Quiz>()
                    for (doc in task.result) {
                        quizzes.add(Quiz(
                            doc.id,
                            doc.getString("titulo") ?: "",
                            doc.getString("descripcion") ?: "",
                            doc.getString("categoria") ?: "",
                            doc.getLong("preguntas") ?: 0L,
                            doc.getLong("vecesJugado") ?: 0L
                        ))
                    }
                    rvQuizzes.adapter = QuizAdapter(quizzes)
                } else {
                    Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                }
            }
    }

    // Flecha: vuelve al Menú
    fun volver(view: View) {
        finish()
    }

    fun abrirIA(view: View) {
        startActivity(Intent(this, IAActivity::class.java))
    }

    fun abrirAgregar(view: View) {
        startActivity(Intent(this, AgregarActivity::class.java))
    }

    fun abrirEditar(view: View) {
        startActivity(Intent(this, EditarActivity::class.java))
    }

    // Basurero de una fila: guarda cuál quiz es y muestra el aviso
    fun mostrarAvisoEliminar(id: String) {
        idAEliminar = id
        findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.VISIBLE
    }

    // Eliminar: borra el quiz en Firestore y recarga la Lista
    fun confirmarEliminar(view: View) {
        val uid = FirebaseAuth.getInstance().currentUser!!.uid
        FirebaseFirestore.getInstance()
            .collection("usuarios").document(uid).collection("quizzes")
            .document(idAEliminar)
            .delete()
            .addOnCompleteListener { task ->
                findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.GONE
                if (task.isSuccessful) {
                    Toast.makeText(this, getString(R.string.msgQuizEliminado), Toast.LENGTH_SHORT).show()
                    cargarQuizzes()
                } else {
                    Toast.makeText(this, task.exception?.message, Toast.LENGTH_LONG).show()
                }
            }
    }

    // Cancelar: esconde el aviso
    fun cancelarEliminar(view: View) {
        findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.GONE
    }


    // X: cierra la sesión en Firebase y vuelve al Login
    fun cerrarSesion(view: View) {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, MainActivity::class.java))
        finishAffinity()
    }


}
