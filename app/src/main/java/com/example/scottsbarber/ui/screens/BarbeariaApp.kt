package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.scottsbarber.ui.navigation.BarraNavegacao
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorFundoEscuro
import com.example.scottsbarber.ui.theme.CorVinho
import com.example.scottsbarber.viewmodel.BarbeariaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarbeariaApp(vm: BarbeariaViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.uiState.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val exibirBarras = currentRoute != "login" && currentRoute != "cadastro"

    Scaffold(
        topBar = {
            if (exibirBarras) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentCut, contentDescription = null, tint = CorBrancoDestaque)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Scotts Barber",
                                color = CorBrancoDestaque,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { vm.carregarDadosGerais() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Atualizar", tint = CorBrancoDestaque)
                        }
                        IconButton(onClick = {
                            vm.logout {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Sair", tint = CorBrancoDestaque)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CorVinho)
                )
            }
        },
        bottomBar = {
            if (exibirBarras) {
                BarraNavegacao(
                    currentRoute = currentRoute,
                    isAdm = state.usuarioLogado?.role == "adm",
                    onNavigate = { route ->
                        if (route == "novo_agendamento") {
                            vm.selecionarAgendamentoParaEdicao(null)
                        }
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CorFundoEscuro)
                .padding(padding)
        ) {
            NavHost(navController = navController, startDestination = "login") {
                composable("login") {
                    LoginScreen(
                        onLogin = { email, senha ->
                            vm.login(email, senha) {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        },
                        onIrParaCadastro = {
                            vm.limparErro()
                            navController.navigate("cadastro")
                        }
                    )
                }

                composable("cadastro") {
                    CadastroScreen(
                        onCadastrar = { nome, email, senha, isAdm ->
                            vm.cadastrar(nome, email, senha, isAdm) {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        },
                        onVoltar = { navController.popBackStack() }
                    )
                }

                composable("home") {
                    HomeScreen(
                        state = state,
                        onIrParaAgendar = { navController.navigate("novo_agendamento") },
                        onIrParaAgenda = { navController.navigate("agendamentos") }
                    )
                }

                composable("agendamentos") {
                    AgendamentosScreen(
                        state = state,
                        onCancelar = { id -> vm.cancelarAgendamento(id) },
                        onExcluir = { id -> vm.excluirAgendamento(id) },
                        onEditar = { agendamento ->
                            vm.selecionarAgendamentoParaEdicao(agendamento)
                            navController.navigate("novo_agendamento")
                        }
                    )
                }

                composable("novo_agendamento") {
                    NovoAgendamentoScreen(
                        state = state,
                        onSalvar = { barbeiro, servico, data, horario, desc, itens ->
                            vm.salvarAgendamento(barbeiro, servico, data, horario, desc, itens) {
                                navController.navigate("agendamentos")
                            }
                        }
                    )
                }

                composable("produtos") {
                    ProdutosScreen(
                        state = state,
                        onSalvarProduto = { id, nome, desc, preco -> vm.salvarProduto(id, nome, desc, preco) },
                        onDeletarProduto = { id -> vm.deletarProduto(id) }
                    )
                }
            }

            state.erro?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFB00020)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(msg, color = CorBrancoDestaque, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        TextButton(onClick = { vm.limparErro() }) {
                            Text("OK", color = CorBrancoDestaque, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CorBrancoDestaque)
                }
            }
        }
    }
}