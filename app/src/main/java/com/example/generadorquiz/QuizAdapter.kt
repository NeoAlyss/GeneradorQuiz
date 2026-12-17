package com.example.generadorquiz

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class QuizAdapter(val quizzes: List<Quiz>) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    // Guarda los componentes de una fila para no buscarlos cada vez
    class QuizViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloItem)
        val txtInfo: TextView = view.findViewById(R.id.txtInfoItem)
        val txtVecesJugado: TextView = view.findViewById(R.id.txtVecesJugadoItem)
        val btnJugar: ImageButton = view.findViewById(R.id.btnJugarItem)
        val btnEliminar: ImageButton = view.findViewById(R.id.btnEliminarItem)
    }

    // Crea una fila nueva a partir de item_quiz.xml
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_quiz, parent, false)
        return QuizViewHolder(view)
    }

    // Cuántas filas tiene la lista
    override fun getItemCount(): Int {
        return quizzes.size
    }

    // Llena una fila con los datos del quiz que le toca
    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val quiz = quizzes[position]
        val context = holder.itemView.context

        holder.txtTitulo.text = quiz.titulo
        holder.txtInfo.text = context.getString(R.string.txtInfoItem, quiz.preguntas, quiz.categoria)
        holder.txtVecesJugado.text = context.getString(R.string.txtVecesJugadoItem, quiz.vecesJugado)

        // Botón ▶: suma 1 a las veces jugado de ESTA fila y lo guarda en Firestore
        holder.btnJugar.setOnClickListener {
            quiz.vecesJugado++
            holder.txtVecesJugado.text = context.getString(R.string.txtVecesJugadoItem, quiz.vecesJugado)

            val uid = FirebaseAuth.getInstance().currentUser!!.uid
            FirebaseFirestore.getInstance()
                .collection("usuarios").document(uid).collection("quizzes")
                .document(quiz.id)
                .update("vecesJugado", quiz.vecesJugado)
        }

        // Basurero: le avisa a la Lista cuál quiz se quiere eliminar
        holder.btnEliminar.setOnClickListener {
            (context as ListaActivity).mostrarAvisoEliminar(quiz.id)
        }

        // Tocar la fila: abre el Detalle con los datos de este quiz
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalleActivity::class.java)
            intent.putExtra("id", quiz.id)
            intent.putExtra("titulo", quiz.titulo)
            intent.putExtra("categoria", quiz.categoria)
            intent.putExtra("preguntas", quiz.preguntas)
            intent.putExtra("vecesJugado", quiz.vecesJugado)
            context.startActivity(intent)
        }
    }
}