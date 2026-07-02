package com.example.loja_de_jogos_digitais.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 é como o emulador enxerga o localhost do seu computador
    // Se for testar no celular físico, troque pelo IP da sua máquina na rede Wi-Fi (ex: 192.168.1.15)
    private const val BASE_URL = "http://192.168.0.9:8000/"

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}