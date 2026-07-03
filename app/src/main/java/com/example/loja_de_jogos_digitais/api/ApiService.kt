package com.example.loja_de_jogos_digitais.api

// Imports dos seus modelos usando o * para pegar todos os AuthModels
import com.example.loja_de_jogos_digitais.model.*

// Imports do Retrofit
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Header // <--- ESSE ERA O QUE FALTAVA PRO ERRO "Header" SUMIR!

interface ApiService {

    @POST("/auth/login")
    fun realizarLogin(@Body request: LoginRequest): Call<LoginResponse>

    @POST("/auth/cadastro")
    fun realizarCadastro(@Body request: CadastroRequest): Call<CadastroResponse>

    @GET("/jogos/recomendados")
    fun getJogosRecomendados(@Query("limite") limite: Int = 1): Call<List<Jogo>>

    @GET("/jogos/mais-avaliados")
    fun getJogosMaisAvaliados(): Call<List<Jogo>>

    @GET("/jogos/mais-vendidos")
    fun getJogosMaisVendidos(): Call<List<Jogo>>

    @GET("jogos")
    fun buscarJogos(@Query("busca") termo: String?): Call<RespostaBuscaJogos>

    @GET("jogos/{id}")
    fun getJogoDetalhes(@Path("id") id: Int): Call<Jogo>

    @GET("sincronizar/meus-dados")
    fun getMeusDados(
        @Header("Authorization") token: String
    ): Call<MeusDadosResponse>

    @GET("sincronizar/biblioteca")
    fun getBibliotecaSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarBibliotecaResponse>

    @GET("sincronizar/historico-compras")
    fun getComprasSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarComprasResponse>

    @GET("sincronizar/minhas-avaliacoes")
    fun getAvaliacoesSinc(
        @Header("Authorization") token: String
    ): Call<SincronizarAvaliacoesResponse>

    @POST("compras")
    fun comprarJogo(
        @Header("Authorization") token: String,
        @Body request: CompraRequest
    ): Call<CompraResponse>

    @POST("compras/presente")
    fun comprarPresente(
        @Header("Authorization") token: String,
        @Body request: CompraPresenteRequest
    ): Call<CompraPresenteResponse>

    @POST("avaliacoes")
    fun enviarAvaliacao(
        @Header("Authorization") token: String,
        @Body request: AvaliacaoRequest
    ): Call<AvaliacaoResponse>
}