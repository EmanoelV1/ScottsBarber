package com.example.scottsbarber.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Servico(
    val id: String = "",
    val nome: String,
    val preco: Double,
    @SerialName("slots_necessarios") val slotsNecessarios: Int = 1
)