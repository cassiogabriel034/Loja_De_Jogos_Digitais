package com.example.loja_de_jogos_digitais.database

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("loja_jogos_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "token_acesso"
        private const val KEY_USER_ID = "usuario_id"
        private const val KEY_USER_NAME = "usuario_nome"
        private const val KEY_USER_EMAIL = "usuario_email"
    }

    fun salvarSessao(token: String, id: Int, nome: String, email: String) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putInt(KEY_USER_ID, id)
            putString(KEY_USER_NAME, nome)
            putString(KEY_USER_EMAIL, email)
            apply()
        }
    }

    fun obterToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun obterUsuarioId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun obterUsuarioNome(): String? = prefs.getString(KEY_USER_NAME, "")
    fun obterUsuarioEmail(): String? = prefs.getString(KEY_USER_EMAIL, "")

    fun estaLogado(): Boolean = obterToken() != null

    fun encerrarSessao() {
        prefs.edit().clear().apply()
    }
}