package com.example.loja_de_jogos_digitais.database

import android.content.Context
import android.content.SharedPreferences

/**
 * Gerenciador de sessão baseado em SharedPreferences.
 * Armazena e recupera dados de autenticação e informações básicas do usuário logado.
 */
class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("loja_jogos_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TOKEN = "token_acesso"
        private const val KEY_USER_ID = "usuario_id"
        private const val KEY_USER_NAME = "usuario_nome"
        private const val KEY_USER_EMAIL = "usuario_email"
    }

    /**
     * Persiste os dados da sessão após o login bem-sucedido.
     */
    fun salvarSessao(token: String, id: Int, nome: String, email: String) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putInt(KEY_USER_ID, id)
            putString(KEY_USER_NAME, nome)
            putString(KEY_USER_EMAIL, email)
            apply()
        }
    }

    // Métodos para recuperação de dados persistidos
    fun obterToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun obterUsuarioId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun obterUsuarioNome(): String? = prefs.getString(KEY_USER_NAME, "")
    fun obterUsuarioEmail(): String? = prefs.getString(KEY_USER_EMAIL, "")

    /**
     * Verifica se existe um token de acesso válido armazenado.
     */
    fun estaLogado(): Boolean = obterToken() != null

    /**
     * Remove todos os dados da sessão, realizando o logout lógico no dispositivo.
     */
    fun encerrarSessao() {
        prefs.edit().clear().apply()
    }
}
