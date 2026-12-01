package com.example.scottsbarber.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.scottsbarber.ui.theme.CorBrancoDestaque
import com.example.scottsbarber.ui.theme.CorCardEscuro
import com.example.scottsbarber.ui.theme.CorCinzaInativo
import com.example.scottsbarber.ui.theme.CorVinho

@Composable
fun CadastroScreen(
    onCadastrar: (String, String, String, Boolean) -> Unit,
    onVoltar: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var isAdm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Criar Nova Conta", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Seu Nome Completo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("E-mail") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = senha,
            onValueChange = { senha = it },
            label = { Text("Senha (mín. 6 caracteres)") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CorCardEscuro),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Sou Barbeiro / Administrador", fontWeight = FontWeight.Bold, color = CorBrancoDestaque)
                    Text("Habilita gestão de agenda e produtos", fontSize = 12.sp, color = CorCinzaInativo)
                }
                Switch(
                    checked = isAdm,
                    onCheckedChange = { isAdm = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = CorBrancoDestaque, checkedTrackColor = CorVinho)
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onCadastrar(nome, email, senha, isAdm) },
            colors = ButtonDefaults.buttonColors(containerColor = CorVinho, contentColor = CorBrancoDestaque),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("CONCLUIR CADASTRO", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onVoltar) {
            Text("Voltar para o Login", color = CorBrancoDestaque)
        }
    }
}