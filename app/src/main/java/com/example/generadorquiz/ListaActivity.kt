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

class ListaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Datos de la lista (por ahora escritos en el código)
        val quizzes = listOf(
            Quiz("Capitales de Sudamérica", "Geografía", 10, 0),
            Quiz("Sistema Solar", "Ciencias", 8, 0),
            Quiz("Historia de Chile", "Historia", 12, 0),
            Quiz("Tablas de multiplicar", "Matemáticas", 10, 0),
            Quiz("Animales de Chile", "Ciencias", 6, 0),
            Quiz("Banderas del mundo", "Geografía", 15, 0)
        )

        // Conectar el RecyclerView con su adaptador
        val rvQuizzes = findViewById<RecyclerView>(R.id.rvQuizzesLista)
        rvQuizzes.layoutManager = LinearLayoutManager(this)
        rvQuizzes.adapter = QuizAdapter(quizzes)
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

    // Basurero: muestra el aviso
    fun mostrarAvisoEliminar(view: View) {
        findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.VISIBLE
    }

    // Cancelar: esconde el aviso
    fun cancelarEliminar(view: View) {
        findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.GONE
    }

    // Eliminar: Toast y esconde el aviso
    fun confirmarEliminar(view: View) {
        Toast.makeText(this, getString(R.string.msgQuizEliminado), Toast.LENGTH_SHORT).show()
        findViewById<LinearLayout>(R.id.layoutAvisoEliminar).visibility = View.GONE
    }

    // X: cierra la sesión en Firebase y vuelve al Login
    fun cerrarSesion(view: View) {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, MainActivity::class.java))
        finishAffinity()
    }


}
