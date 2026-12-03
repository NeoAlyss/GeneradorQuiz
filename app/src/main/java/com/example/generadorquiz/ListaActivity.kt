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
    }

    // Flecha: vuelve al Menú
    fun volver(view: View) {
        finish()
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

    // X: vuelve al Login y cierra todas las pantallas abiertas (signOut en el commit 12)
    fun cerrarSesion(view: View) {
        startActivity(Intent(this, MainActivity::class.java))
        finishAffinity()
    }
}
