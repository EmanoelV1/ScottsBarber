package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.data.model.Perfil
import com.example.scottsbarber.data.model.Servico
import com.example.scottsbarber.data.util.HorarioUtils
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCardEscuro
import com.example.scottsbarber.ui.theme.CorVinho
import com.example.scottsbarber.viewmodel.BarbeariaUiState

@Composable
fun NovoAgendamentoScreen(
    state: BarbeariaUiState,
    onSalvar: (Perfil, Servico, String, String, String, List<String>) -> Unit
) {
    val emEdicao = state.agendamentoEmEdicao

    var barbeiroSelecionado by remember(state.barbeiros) {
        mutableStateOf(
            state.barbeiros.find { it.id == emEdicao?.barbeiroId } ?: state.barbeiros.firstOrNull()
        )
    }
    var servicoSelecionado by remember(state.servicos) {
        mutableStateOf(
            state.servicos.find { it.id == emEdicao?.servicoId } ?: state.servicos.firstOrNull()
        )
    }
    var dataEscolhida by remember { mutableStateOf(emEdicao?.data ?: "2026-12-01") }
    var horarioEscolhido by remember { mutableStateOf(emEdicao?.horarioInicio ?: "") }
    var descricaoPrevia by remember { mutableStateOf(emEdicao?.descricaoPrevia ?: "") }

    val itensSelecionados = remember {
        mutableStateListOf<String>().apply {
            emEdicao?.itensAdicionais?.split(", ")?.filter { it.isNotBlank() }?.let { addAll(it) }
        }
    }

    val horariosLivres = remember(state.agendamentos, barbeiroSelecionado, servicoSelecionado, dataEscolhida) {
        val b = barbeiroSelecionado
        val s = servicoSelecionado
        if (b == null || s == null) emptyList()
        else {
            val agendamentosDoDia = state.agendamentos.filter { it.barbeiroId == b.id && it.data == dataEscolhida }
            HorarioUtils.calcularHorariosDisponiveis(
                agendamentosDoDia = agendamentosDoDia,
                slotsNecessarios = s.slotsNecessarios,
                ignorarAgendamentoId = emEdicao?.id
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = if (emEdicao == null) "Novo Agendamento" else "Editar Agendamento",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CorBrancoDestaque
        )
        Spacer(Modifier.height(16.dp))

        Text("1. Escolha o Barbeiro", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(8.dp))
        if (state.barbeiros.isEmpty()) {
            Text(
                "Nenhum barbeiro cadastrado ainda. Crie uma conta marcando a opção 'Sou Barbeiro / ADM'.",
                color = Color(0xFFFFB74D),
                fontSize = 13.sp
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.barbeiros.forEach { barbeiro ->
                    val selecionado = barbeiroSelecionado?.id == barbeiro.id
                    FilterChip(
                        selected = selecionado,
                        onClick = {
                            barbeiroSelecionado = barbeiro
                            horarioEscolhido = ""
                        },
                        label = { Text(barbeiro.nome, color = CorBrancoDestaque) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CorVinho,
                            containerColor = CorCardEscuro
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("2. Escolha o Serviço", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(8.dp))
        state.servicos.forEach { servico ->
            val selecionado = servicoSelecionado?.id == servico.id
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (selecionado) CorVinho else CorCardEscuro
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        servicoSelecionado = servico
                        horarioEscolhido = ""
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(servico.nome, fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
                        Text(
                            text = if (servico.slotsNecessarios == 2) "Ocupa 2 horários seguidos (1 hora)" else "Ocupa 1 horário (30 min)",
                            fontSize = 12.sp,
                            color = CorBrancoDestaque.copy(alpha = 0.8f)
                        )
                    }
                    Text("R$ ${"%.2f".format(servico.preco)}", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("3. Data (Formato AAAA-MM-DD)", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = dataEscolhida,
            onValueChange = {
                dataEscolhida = it
                horarioEscolhido = ""
            },
            label = { Text("Ex: 2026-12-05") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "4. Horários Disponíveis (08h às 18h • 30 min)",
            fontWeight = FontWeight.Bold,
            color = CorBrancoDestaque
        )
        Spacer(Modifier.height(8.dp))

        if (horariosLivres.isEmpty()) {
            Text("Nenhum horário disponível para esta data/serviço.", color = Color.Red)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(horariosLivres) { slot ->
                    val selecionado = horarioEscolhido == slot
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selecionado) CorVinho else CorCardEscuro)
                            .border(
                                width = 1.dp,
                                color = if (selecionado) CorBrancoDestaque else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { horarioEscolhido = slot }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(slot, color = CorBrancoDestaque, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("5. Escolher Itens Adicionais (Opcional)", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(6.dp))
        state.produtos.forEach { prod ->
            val marcado = itensSelecionados.contains(prod.nome)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (marcado) itensSelecionados.remove(prod.nome) else itensSelecionados.add(prod.nome)
                    }
                    .padding(vertical = 4.dp)
            ) {
                Checkbox(
                    checked = marcado,
                    onCheckedChange = {
                        if (it) itensSelecionados.add(prod.nome) else itensSelecionados.remove(prod.nome)
                    }
                )
                Text("${prod.nome} (+ R$ ${"%.2f".format(prod.preco)})", color = CorBrancoDestaque)
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("6. Descreva previamente o que deseja fazer", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = descricaoPrevia,
            onValueChange = { descricaoPrevia = it },
            label = { Text("Ex: Degradê navalhado na zero e alinhar a barba...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val b = barbeiroSelecionado
                val s = servicoSelecionado
                if (b != null && s != null) {
                    onSalvar(b, s, dataEscolhida, horarioEscolhido, descricaoPrevia, itensSelecionados.toList())
                }
            },
            enabled = barbeiroSelecionado != null && servicoSelecionado != null && horarioEscolhido.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = CorVinho, contentColor = CorBrancoDestaque),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (emEdicao == null) "CONFIRMAR AGENDAMENTO" else "SALVAR ALTERAÇÕES",
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}