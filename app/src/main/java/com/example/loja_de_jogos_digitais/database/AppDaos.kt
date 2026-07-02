package com.example.loja_de_jogos_digitais.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface JogoDao {
    // Biblioteca
    @Query("SELECT * FROM biblioteca")
    fun obterBiblioteca(): List<LocalBiblioteca>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun salvarBiblioteca(itens: List<LocalBiblioteca>)

    @Query("UPDATE biblioteca SET ultimaSessao = :sessao WHERE idBiblioteca = :id")
    fun atualizarSessao(id: Int, sessao: String)

    // Histórico de Compras
    @Query("SELECT * FROM historico_compras ORDER BY dataCompra DESC")
    fun obterHistoricoCompras(): List<LocalCompra>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun salvarHistoricoCompras(compras: List<LocalCompra>)

    // Minhas Avaliações
    @Query("SELECT * FROM minhas_avaliacoes")
    fun obterMinhasAvaliacoes(): List<LocalAvaliacao>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun salvarMinhasAvaliacoes(avaliacoes: List<LocalAvaliacao>)

    // Perfil do Usuário
    @Query("SELECT * FROM perfil_usuario WHERE id = :usuarioId LIMIT 1")
    fun obterPerfil(usuarioId: Int): LocalPerfil?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun salvarPerfil(perfil: LocalPerfil)

    // Limpa os dados locais ao fazer Logout
    @Query("DELETE FROM biblioteca")
    fun limparBiblioteca()
}