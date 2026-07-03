package com.example.loja_de_jogos_digitais.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton que gerencia a instância do Retrofit para o projeto.
 * Centraliza a configuração da URL base e dos conversores de dados.
 */
object RetrofitClient {
    
    // URL base da API. Em ambiente de desenvolvimento, utilize o IP da máquina local.
    private const val BASE_URL = "http://192.168.0.9:8000/"

    /**
     * Instância lazy do serviço ApiService.
     * Garante que o Retrofit seja inicializado apenas quando for necessário.
     */
    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}
