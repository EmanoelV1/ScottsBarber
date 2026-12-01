package com.example.scottsbarber.data.repository

import com.example.scottsbarber.data.model.Agendamento
import com.example.scottsbarber.data.model.Perfil
import com.example.scottsbarber.data.model.Servico
import com.example.scottsbarber.data.remote.SupabaseModule
import com.example.scottsbarber.data.model.Produto
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest

class BarbeariaRepository {
    private val auth = SupabaseModule.client.auth
    private val db = SupabaseModule.client.postgrest

    suspend fun login(email: String, senha: String): Perfil {
        auth.signInWith(Email) {
            this.email = email
            this.password = senha
        }
        val uid = auth.currentUserOrNull()?.id ?: throw Exception("Usuário não encontrado")
        return db["perfis"].select { filter { eq("id", uid) } }.decodeSingle<Perfil>()
    }

    suspend fun cadastrar(nome: String, email: String, senha: String, isAdm: Boolean): Perfil {
        auth.signUpWith(Email) {
            this.email = email
            this.password = senha
        }
        val uid = auth.currentUserOrNull()?.id ?: throw Exception("Erro ao criar conta")
        val novoPerfil = Perfil(id = uid, nome = nome, email = email, role = if (isAdm) "adm" else "cliente")
        db["perfis"].insert(novoPerfil)
        return novoPerfil
    }

    suspend fun logout() {
        auth.signOut()
    }

    suspend fun listarBarbeiros(): List<Perfil> =
        db["perfis"].select { filter { eq("role", "adm") } }.decodeList()

    suspend fun listarServicos(): List<Servico> =
        db["servicos"].select().decodeList()

    suspend fun listarProdutos(): List<Produto> =
        db["produtos"].select().decodeList()

    suspend fun salvarProduto(produto: Produto) {
        if (produto.id == null) {
            db["produtos"].insert(produto)
        } else {
            db["produtos"].update(produto) { filter { eq("id", produto.id) } }
        }
    }

    suspend fun deletarProduto(id: String) {
        db["produtos"].delete { filter { eq("id", id) } }
    }

    suspend fun listarAgendamentos(): List<Agendamento> =
        db["agendamentos"].select().decodeList()

    suspend fun criarOuAtualizarAgendamento(agendamento: Agendamento) {
        if (agendamento.id == null) {
            db["agendamentos"].insert(agendamento)
        } else {
            db["agendamentos"].update(agendamento) { filter { eq("id", agendamento.id) } }
        }
    }

    suspend fun cancelarAgendamento(id: String) {
        db["agendamentos"].update({ set("status", "cancelado") }) {
            filter { eq("id", id) }
        }
    }

    suspend fun excluirAgendamentoDefinitivo(id: String) {
        db["agendamentos"].delete { filter { eq("id", id) } }
    }
}