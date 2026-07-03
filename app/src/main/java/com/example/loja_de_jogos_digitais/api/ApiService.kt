package com.example.loja_de_jogos_digitais.api

import com.example.loja_de_jogos_digitais.model.*
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.*

/**
 * Interface que define as rotas da API REST para o aplicativo Loja de Jogos.
 * Utiliza as anotações do Retrofit para mapear as requisições HTTP.
 */
interface ApiService {

    // --- Autenticação ---

    /** Realiza o login do usuário. */
    @POST("/auth/login")
    fun realizarLogin(@Body request: LoginRequest): Call<LoginResponse>

    /** Registra um novo usuário no sistema. */
    @POST("/auth/cadastro")
    fun realizarCadastro(@Body request: CadastroRequest): Call<CadastroResponse>

    // --- Catálogo de Jogos ---

    /** Obtém uma lista de jogos recomendados. */
    @GET("/jogos/recomendados")
    fun getJogosRecomendados(@Query("limite") limite: Int = 1): Call<List<Jogo>>

    /** Obtém a lista de jogos com as maiores notas. */
    @GET("/jogos/mais-avaliados")
    fun getJogosMaisAvaliados(): Call<List<Jogo>>

    /** Obtém a lista de jogos com maior volume de vendas. */
    @GET("/jogos/mais-vendidos")
    fun getJogosMaisVendidos(): Call<List<Jogo>>

    /** Busca jogos por termo de pesquisa. */
    @GET("jogos")
    fun buscarJogos(@Query("busca") termo: String?): Call<RespostaBuscaJogos>

    /** Obtém os detalhes completos de um jogo específico. */
    @GET("jogos/{id}")
    fun getJogoDetalhes(@Path("id") id: Int): Call<Jogo>

    // --- Sincronização de Dados ---

    /** Recupera dados do perfil do usuário logado. */
    @GET("sincronizar/meus-dados")
    fun getMeusDados(
        @Header("Authorization") token: String
    ): Call<MeusDadosResponse>

    /** Recupera a biblioteca de jogos do usuário para sincronização local. */
    @GET("sincronizar/biblioteca")
    fun getBibliotecaSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarBibliotecaResponse>

    /** Recupera o histórico de compras do usuário para sincronização local. */
    @GET("sincronizar/historico-compras")
    fun getComprasSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarComprasResponse>

    /** Recupera as avaliações feitas pelo usuário para sincronização local. */
    @GET("sincronizar/minhas-avaliacoes")
    fun getAvaliacoesSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarAvaliacoesResponse>

    // --- Transações e Avaliações ---

    /** Realiza a compra de um jogo para a conta atual. */
    @POST("compras")
    fun comprarJogo(
        @Header("Authorization") token: String,
        @Body request: CompraRequest
    ): Call<CompraResponse>

    /** Envia um jogo como presente para outro usuário. */
    @POST("compras/presente")
    fun comprarPresente(
        @Header("Authorization") token: String,
        @Body request: CompraPresenteRequest
    ): Call<CompraPresenteResponse>

    /** Envia uma nova avaliação (nota e comentário) para um jogo. */
    @POST("avaliacoes")
    fun enviarAvaliacao(
        @Header("Authorization") token: String,
        @Body request: AvaliacaoRequest
    ): Call<AvaliacaoResponse>

    // --- Gestão de Conta ---

    /** Remove permanentemente a conta do usuário e todos os dados vinculados. */
    @DELETE("usuarios/minha-conta")
    fun apagarConta(
        @Header("Authorization") token: String
    ): Call<ResponseBody>
}
