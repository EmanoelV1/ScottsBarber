package com.example.scottsbarber.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.scottsbarber.data.model.Agendamento
import com.example.scottsbarber.data.model.Perfil
import com.example.scottsbarber.data.model.Produto
import com.example.scottsbarber.data.model.Servico
import com.example.scottsbarber.data.repository.BarbeariaRepository
import com.example.scottsbarber.data.util.HorarioUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BarbeariaViewModel : ViewModel() {
    private val repository = BarbeariaRepository()

    private val _uiState = MutableStateFlow(BarbeariaUiState())
    val uiState: StateFlow<BarbeariaUiState> = _uiState.asStateFlow()

    fun limparErro() {
        _uiState.value = _uiState.value.copy(erro = null)
    }

    fun login(email: String, senha: String, onSuccess: () -> Unit) {
        if (email.isBlank() || senha.isBlank()) {
            _uiState.value = _uiState.value.copy(erro = "Preencha e-mail e senha.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, erro = null)
            try {
                val perfil = repository.login(email, senha)
                _uiState.value = _uiState.value.copy(usuarioLogado = perfil)
                carregarDadosGerais()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Falha no login: ${e.message}")
            }
        }
    }

    fun cadastrar(nome: String, email: String, senha: String, isAdm: Boolean, onSuccess: () -> Unit) {
        if (nome.isBlank() || !email.contains("@") || senha.length < 6) {
            _uiState.value = _uiState.value.copy(erro = "Validação: Nome obrigatório, e-mail válido e senha com mín. 6 dígitos.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, erro = null)
            try {
                val perfil = repository.cadastrar(nome, email, senha, isAdm)
                _uiState.value = _uiState.value.copy(usuarioLogado = perfil)
                carregarDadosGerais()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro no cadastro: ${e.message}")
            }
        }
    }

    fun carregarDadosGerais() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, erro = null)
            try {
                val barbeiros = repository.listarBarbeiros()
                val servicos = repository.listarServicos()
                val produtos = repository.listarProdutos()
                val agendamentos = repository.listarAgendamentos()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    barbeiros = barbeiros,
                    servicos = servicos,
                    produtos = produtos,
                    agendamentos = agendamentos
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao carregar dados: ${e.message}")
            }
        }
    }

    fun selecionarAgendamentoParaEdicao(agendamento: Agendamento?) {
        _uiState.value = _uiState.value.copy(agendamentoEmEdicao = agendamento)
    }

    fun salvarAgendamento(
        barbeiro: Perfil,
        servico: Servico,
        data: String,
        horario: String,
        descricaoPrevia: String,
        itensAdicionais: List<String>,
        onSuccess: () -> Unit
    ) {
        val usuario = _uiState.value.usuarioLogado ?: return
        if (data.isBlank() || horario.isBlank()) {
            _uiState.value = _uiState.value.copy(erro = "Selecione uma data e um horário disponível.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, erro = null)
            try {
                val agendamentosAtuais = repository.listarAgendamentos()
                val agendamentosDoBarbeiroNoDia = agendamentosAtuais.filter {
                    it.barbeiroId == barbeiro.id && it.data == data
                }
                val disponiveis = HorarioUtils.calcularHorariosDisponiveis(
                    dataSelecionada = data,
                    agendamentosDoDia = agendamentosDoBarbeiroNoDia,
                    slotsNecessarios = servico.slotsNecessarios,
                    ignorarAgendamentoId = _uiState.value.agendamentoEmEdicao?.id
                )

                if (!disponiveis.contains(horario)) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        erro = "Horário indisponível ou já expirado! Escolha outro."
                    )
                    return@launch
                }

                val novoOuEditado = Agendamento(
                    id = _uiState.value.agendamentoEmEdicao?.id,
                    clienteId = usuario.id,
                    clienteNome = usuario.nome,
                    barbeiroId = barbeiro.id,
                    barbeiroNome = barbeiro.nome,
                    servicoId = servico.id,
                    servicoNome = servico.nome,
                    slotsOcupados = servico.slotsNecessarios,
                    data = data,
                    horarioInicio = horario,
                    descricaoPrevia = descricaoPrevia,
                    itensAdicionais = itensAdicionais.joinToString(", "),
                    status = "ativo"
                )

                repository.criarOuAtualizarAgendamento(novoOuEditado)
                _uiState.value = _uiState.value.copy(agendamentoEmEdicao = null)
                carregarDadosGerais()
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao agendar: ${e.message}")
            }
        }
    }

    fun cancelarAgendamento(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.cancelarAgendamento(id)
                carregarDadosGerais()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao cancelar: ${e.message}")
            }
        }
    }

    fun excluirAgendamento(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.excluirAgendamentoDefinitivo(id)
                carregarDadosGerais()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao excluir: ${e.message}")
            }
        }
    }

    fun salvarProduto(id: String?, nome: String, descricao: String, precoStr: String) {
        val preco = precoStr.replace(",", ".").toDoubleOrNull()
        if (nome.isBlank() || descricao.isBlank() || preco == null || preco <= 0) {
            _uiState.value = _uiState.value.copy(erro = "Preencha nome, descrição e um preço válido.")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.salvarProduto(Produto(id = id, nome = nome, descricao = descricao, preco = preco))
                carregarDadosGerais()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao salvar produto: ${e.message}")
            }
        }
    }

    fun deletarProduto(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                repository.deletarProduto(id)
                carregarDadosGerais()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, erro = "Erro ao remover produto: ${e.message}")
            }
        }
    }

    fun logout(onLogout: () -> Unit) {
        viewModelScope.launch {
            try { repository.logout() } catch (_: Exception) {}
            _uiState.value = BarbeariaUiState()
            onLogout()
        }
    }
}