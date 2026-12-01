package com.example.scottsbarber.viewmodel

import com.example.scottsbarber.data.model.Agendamento
import com.example.scottsbarber.data.model.Perfil
import com.example.scottsbarber.data.model.Produto
import com.example.scottsbarber.data.model.Servico

data class BarbeariaUiState(
    val isLoading: Boolean = false,
    val erro: String? = null,
    val usuarioLogado: Perfil? = null,
    val barbeiros: List<Perfil> = emptyList(),
    val servicos: List<Servico> = emptyList(),
    val produtos: List<Produto> = emptyList(),
    val agendamentos: List<Agendamento> = emptyList(),
    val agendamentoEmEdicao: Agendamento? = null
)