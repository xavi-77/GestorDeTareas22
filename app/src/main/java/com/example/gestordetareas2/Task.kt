package com.example.gestordetareas2

data class Task(

    val id: String = "",

    val titulo: String = "",

    val descripcion: String = "",

    val fecha: String = "",

    val prioridad: String = "Normal",

    val estado: Boolean = false,

    val userId: String = ""
)