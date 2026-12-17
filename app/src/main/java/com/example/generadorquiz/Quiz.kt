package com.example.generadorquiz

data class Quiz(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val preguntas: Long,
    var vecesJugado: Long
)