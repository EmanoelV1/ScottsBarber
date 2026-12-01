package com.example.scottsbarber.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Produto(
    val id: String? = null,
    val nome: String,
    val descricao: String,
    val preco: Double
)