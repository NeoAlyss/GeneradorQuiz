package com.example.generadorquiz

data class Quiz(
    val titulo: String,
    val categoria: String,
    val preguntas: Int,
    var vecesJugado: Int
)
