package com.example.loja_de_jogos_digitais.database

import androidx.room.Entity
import androidx.room.PrimaryKey

// Em LocalEntities.kt
@Entity(tableName = "biblioteca")
data class LocalBiblioteca(
    @PrimaryKey val idBiblioteca: Int,
    val jogoFk: Int,
    val titulo: String,
    val preco: Double,
    val classificacaoIndicativa: String,
    val dataAquisicao: String,
    var ultimaSessao: String = "Sem Registros",

    // NOVO CAMPO: Para guardar o link que vem da API
    var capaUrl: String = ""
)

@Entity(tableName = "historico_compras")
data class LocalCompra(
    @PrimaryKey val idCompra: Int,
    val jogoFk: Int,
    val titulo: String,
    val dataCompra: String,
    val valorTotal: Double,
    val quantia: Int,
    val pagamento: String,
    val statusDevolucao: String?,
    val dataSolicitacaoDevolucao: String?
)

@Entity(tableName = "minhas_avaliacoes")
data class LocalAvaliacao(
    @PrimaryKey val idAvaliacao: Int,
    val jogoFk: Int,
    val titulo: String,
    val nota: Int,
    val comentario: String,
    val dataAvaliacao: String
)

@Entity(tableName = "perfil_usuario")
data class LocalPerfil(
    @PrimaryKey val id: Int,
    val nome: String,
    val email: String,
    val telefone: String,
    val localizacao: String,
    val cpf: String,
    val xp: Int,
    val nivel: Int,
    val totalJogos: Int,
    val totalAvaliacoes: Int,
    val totalCompras: Int
)