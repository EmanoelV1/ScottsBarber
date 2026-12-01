package com.example.scottsbarber.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Perfil(
    val id: String,
    val nome: String,
    val email: String,
    val role: String = "cliente"
)