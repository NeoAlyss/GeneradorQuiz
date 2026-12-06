package com.example.generadorquiz

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizAdaptador(val quizzes: List<Quiz>) : RecyclerView.Adapter<QuizAdaptador.QuizViewHolder>() {

    // Guarda los componentes de una fila para no buscarlos cada vez
    class QuizViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTitulo: TextView = view.findViewById(R.id.txtTituloItem)
        val txtInfo: TextView = view.findViewById(R.id.txtInfoItem)
        val txtVecesJugado: TextView = view.findViewById(R.id.txtVecesJugadoItem)
        val btnJugar: ImageButton = view.findViewById(R.id.btnJugarItem)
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

        // Botón ▶: suma 1 a las veces jugado de ESTA fila
        holder.btnJugar.setOnClickListener {
            quiz.vecesJugado++
            holder.txtVecesJugado.text = context.getString(R.string.txtVecesJugadoItem, quiz.vecesJugado)
        }

        // Tocar la fila: abre el Detalle con los datos de este quiz
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetalleActivity::class.java)
            intent.putExtra("titulo", quiz.titulo)
            intent.putExtra("categoria", quiz.categoria)
            intent.putExtra("preguntas", quiz.preguntas)
            intent.putExtra("vecesJugado", quiz.vecesJugado)
            context.startActivity(intent)
        }
    }
}