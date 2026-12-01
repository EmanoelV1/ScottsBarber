package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.data.model.Agendamento
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCardEscuro
import com.example.scottsbarber.ui.theme.CorCinzaInativo
import com.example.scottsbarber.ui.theme.CorVinho
import com.example.scottsbarber.ui.theme.CorVinhoClaro
import com.example.scottsbarber.viewmodel.BarbeariaUiState

@Composable
fun AgendamentosScreen(
    state: BarbeariaUiState,
    onCancelar: (String) -> Unit,
    onExcluir: (String) -> Unit,
    onEditar: (Agendamento) -> Unit
) {
    val usuario = state.usuarioLogado ?: return
    val isAdm = usuario.role == "adm"

    val listaAgendamentos = state.agendamentos
        .filter { if (isAdm) it.barbeiroId == usuario.id else it.clienteId == usuario.id }
        .sortedWith(compareBy({ it.status != "ativo" }, { it.data }, { it.horarioInicio }))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = if (isAdm) "Agenda do Barbeiro (${usuario.nome})" else "Meus Agendamentos",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = CorBrancoDestaque
        )
        Text(
            text = if (isAdm) "Acompanhe seus clientes, descrições, itens e cancele se necessário."
            else "Gerencie, edite ou cancele seus horários marcados.",
            fontSize = 13.sp,
            color = CorCinzaInativo
        )
        Spacer(Modifier.height(16.dp))

        if (listaAgendamentos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = CorCinzaInativo, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Nenhum agendamento encontrado.", color = CorCinzaInativo, fontSize = 16.sp)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listaAgendamentos) { ag ->
                    val ativo = ag.status == "ativo"
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (ativo) CorCardEscuro else Color(0xFF181214)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = if (ativo) CorVinhoClaro else Color.DarkGray,
                                shape = RoundedCornerShape(12.dp)
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${ag.data} • ${ag.horarioInicio}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CorBrancoDestaque
                                )
                                Surface(
                                    color = if (ativo) CorVinho else Color.DarkGray,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (ativo) "CONFIRMADO" else "CANCELADO",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CorBrancoDestaque,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Serviço: ${ag.servicoNome} (${if (ag.slotsOcupados == 2) "60 min / 2 horários" else "30 min"})",
                                color = CorBrancoDestaque,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isAdm) "Cliente: ${ag.clienteNome}" else "Barbeiro: ${ag.barbeiroNome}",
                                color = CorBrancoDestaque
                            )

                            if (ag.descricaoPrevia.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Descrição: \"${ag.descricaoPrevia}\"",
                                    color = CorBrancoDestaque,
                                    fontSize = 13.sp
                                )
                            }

                            if (ag.itensAdicionais.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Itens inclusos: ${ag.itensAdicionais}",
                                    color = CorBrancoDestaque,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                if (!isAdm && ativo) {
                                    OutlinedButton(
                                        onClick = { onEditar(ag) },
                                        modifier = Modifier.padding(end = 8.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Editar", color = CorBrancoDestaque)
                                    }
                                }

                                if (ativo && ag.id != null) {
                                    Button(
                                        onClick = { onCancelar(ag.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CorVinho)
                                    ) {
                                        Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Cancelar", color = CorBrancoDestaque)
                                    }
                                }

                                if (!ativo && ag.id != null) {
                                    TextButton(onClick = { onExcluir(ag.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = null, tint = CorCinzaInativo)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Excluir", color = CorCinzaInativo)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}