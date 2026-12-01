package com.example.scottsbarber.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Agendamento(
    val id: String? = null,
    @SerialName("cliente_id") val clienteId: String,
    @SerialName("cliente_nome") val clienteNome: String,
    @SerialName("barbeiro_id") val barbeiroId: String,
    @SerialName("barbeiro_nome") val barbeiroNome: String,
    @SerialName("servico_id") val servicoId: String,
    @SerialName("servico_nome") val servicoNome: String,
    @SerialName("slots_ocupados") val slotsOcupados: Int,
    val data: String,
    @SerialName("horario_inicio") val horarioInicio: String,
    @SerialName("descricao_previa") val descricaoPrevia: String = "",
    @SerialName("itens_adicionais") val itensAdicionais: String = "",
    val status: String = "ativo"
)