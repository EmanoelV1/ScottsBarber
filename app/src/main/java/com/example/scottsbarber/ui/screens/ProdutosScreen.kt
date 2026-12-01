package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCardEscuro
import com.example.scottsbarber.ui.theme.CorCinzaInativo
import com.example.scottsbarber.ui.theme.CorVinho
import com.example.scottsbarber.viewmodel.BarbeariaUiState

@Composable
fun ProdutosScreen(
    state: BarbeariaUiState,
    onSalvarProduto: (String?, String, String, String) -> Unit,
    onDeletarProduto: (String) -> Unit
) {
    val isAdm = state.usuarioLogado?.role == "adm"

    var exibirDialog by remember { mutableStateOf(false) }
    var idEdicao by remember { mutableStateOf<String?>(null) }
    var nome by remember { mutableStateOf("") }
    var descricao by remember { mutableStateOf("") }
    var preco by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Produtos da Barbearia", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = CorBrancoDestaque)
                Text("Itens disponíveis para compra ou agendamento", fontSize = 12.sp, color = CorCinzaInativo)
            }
            if (isAdm) {
                FloatingActionButton(
                    onClick = {
                        idEdicao = null
                        nome = ""
                        descricao = ""
                        preco = ""
                        exibirDialog = true
                    },
                    containerColor = CorVinho,
                    contentColor = CorBrancoDestaque
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Novo Produto")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (state.produtos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Nenhum produto cadastrado.", color = CorCinzaInativo)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.produtos) { prod ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CorCardEscuro),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prod.nome, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = CorBrancoDestaque)
                                Text(prod.descricao, fontSize = 13.sp, color = CorCinzaInativo)
                                Spacer(Modifier.height(6.dp))
                                Text("R$ ${"%.2f".format(prod.preco)}", fontWeight = FontWeight.ExtraBold, color = CorBrancoDestaque)
                            }
                            if (isAdm) {
                                Row {
                                    IconButton(onClick = {
                                        idEdicao = prod.id
                                        nome = prod.nome
                                        descricao = prod.descricao
                                        preco = prod.preco.toString()
                                        exibirDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar", tint = CorBrancoDestaque)
                                    }
                                    IconButton(onClick = { prod.id?.let { onDeletarProduto(it) } }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = Color(0xFFEF5350))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (exibirDialog) {
        AlertDialog(
            onDismissRequest = { exibirDialog = false },
            containerColor = CorCardEscuro,
            title = {
                Text(
                    text = if (idEdicao == null) "Cadastrar Novo Produto" else "Editar Produto",
                    color = CorBrancoDestaque,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nome,
                        onValueChange = { nome = it },
                        label = { Text("Nome do Produto") }
                    )
                    OutlinedTextField(
                        value = descricao,
                        onValueChange = { descricao = it },
                        label = { Text("Descrição") }
                    )
                    OutlinedTextField(
                        value = preco,
                        onValueChange = { preco = it },
                        label = { Text("Preço (Ex: 35.00)") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSalvarProduto(idEdicao, nome, descricao, preco)
                        exibirDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CorVinho, contentColor = CorBrancoDestaque)
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { exibirDialog = false }) {
                    Text("Cancelar", color = CorBrancoDestaque)
                }
            }
        )
    }
}