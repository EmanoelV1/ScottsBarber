package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCardEscuro
import com.example.scottsbarber.ui.theme.CorCinzaInativo
import com.example.scottsbarber.ui.theme.CorVinho
import com.example.scottsbarber.viewmodel.BarbeariaUiState

@Composable
fun HomeScreen(
    state: BarbeariaUiState,
    onIrParaAgendar: () -> Unit,
    onIrParaAgenda: () -> Unit
) {
    val usuario = state.usuarioLogado ?: return
    val isAdm = usuario.role == "adm"

    val meusAgendamentosAtivos = state.agendamentos
        .filter { it.status == "ativo" && (if (isAdm) it.barbeiroId == usuario.id else it.clienteId == usuario.id) }
        .sortedWith(compareBy({ it.data }, { it.horarioInicio }))

    val proximoAgendamento = meusAgendamentosAtivos.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Olá, ${usuario.nome}!",
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CorBrancoDestaque
        )
        Text(
            text = if (isAdm) "Perfil: Barbeiro / Administrador" else "Bem-vindo à Scotts Barber",
            fontSize = 14.sp,
            color = CorCinzaInativo
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "SEU PRÓXIMO AGENDAMENTO",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = CorBrancoDestaque
        )
        Spacer(Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CorVinho),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CorBrancoDestaque.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                if (proximoAgendamento == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventBusy, contentDescription = null, tint = CorBrancoDestaque, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Sem agendamentos feitos",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CorBrancoDestaque
                            )
                            Text(
                                text = if (isAdm) "Nenhum cliente agendado com você no momento." else "Que tal reservar um horário agora mesmo?",
                                fontSize = 13.sp,
                                color = CorBrancoDestaque.copy(alpha = 0.8f)
                            )
                        }
                    }
                    if (!isAdm) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onIrParaAgendar,
                            colors = ButtonDefaults.buttonColors(containerColor = CorBrancoDestaque, contentColor = CorVinho)
                        ) {
                            Text("Agendar Horário", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = proximoAgendamento.servicoNome,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CorBrancoDestaque
                        )
                        Badge(containerColor = CorBrancoDestaque, contentColor = CorVinho) {
                            Text(
                                text = if (proximoAgendamento.slotsOcupados == 2) "60 MIN (2 Horários)" else "30 MIN",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Data: ${proximoAgendamento.data} às ${proximoAgendamento.horarioInicio}", color = CorBrancoDestaque, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (isAdm) "Cliente: ${proximoAgendamento.clienteNome}" else "Barbeiro: ${proximoAgendamento.barbeiroNome}",
                        color = CorBrancoDestaque
                    )
                    if (proximoAgendamento.descricaoPrevia.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Descrição: \"${proximoAgendamento.descricaoPrevia}\"", color = CorBrancoDestaque, fontSize = 13.sp)
                    }
                    if (proximoAgendamento.itensAdicionais.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text("Itens inclusos: ${proximoAgendamento.itensAdicionais}", color = CorBrancoDestaque, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onIrParaAgenda,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CorBrancoDestaque)
                    ) {
                        Text("Ver todos os agendamentos")
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text("TABELA DE SERVIÇOS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(8.dp))

        state.servicos.forEach { servico ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CorCardEscuro),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(servico.nome, fontWeight = FontWeight.Bold, color = CorBrancoDestaque, fontSize = 16.sp)
                        Text(
                            text = if (servico.slotsNecessarios == 2) "Duração: 1 hora (Cobre 2 horários)" else "Duração: 30 minutos (1 horário)",
                            fontSize = 12.sp,
                            color = CorCinzaInativo
                        )
                    }
                    Text("R$ ${"%.2f".format(servico.preco)}", fontWeight = FontWeight.ExtraBold, color = CorBrancoDestaque)
                }
            }
        }
    }
}