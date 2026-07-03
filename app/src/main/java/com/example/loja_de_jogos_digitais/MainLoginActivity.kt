package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.model.LoginRequest
import com.example.loja_de_jogos_digitais.model.LoginResponse
import com.example.loja_de_jogos_digitais.database.SessionManager
import com.example.loja_de_jogos_digitais.database.SyncManager

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity responsável pelo controle de acesso do usuário (Login).
 * Gerencia a autenticação via API e a persistência da sessão local.
 */
class MainLoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var editUsuario: EditText
    private lateinit var editSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnCadastrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)

        // Verifica se o usuário já possui uma sessão ativa para redirecionar à Home
        if (sessionManager.estaLogado()) {
            iniciarHome()
            return
        }

        setContentView(R.layout.activity_main_login)
        inicializarComponentes()
        configurarListeners()
    }

    /**
     * Mapeia os componentes da interface XML para as variáveis da classe.
     */
    private fun inicializarComponentes() {
        editUsuario = findViewById(R.id.edit_usuario)
        editSenha = findViewById(R.id.edit_senha_l)
        btnEntrar = findViewById(R.id.btnEntrar)
        btnCadastrar = findViewById(R.id.btnCadastrar)
    }

    /**
     * Configura as ações de clique dos botões da tela.
     */
    private fun configurarListeners() {
        btnEntrar.setOnClickListener {
            val emailOuUsuario = editUsuario.text.toString().trim()
            val senha = editSenha.text.toString().trim()

            if (emailOuUsuario.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Por favor, preencha usuário e senha.", Toast.LENGTH_SHORT).show()
            } else {
                fazerLoginNaApi(emailOuUsuario, senha)
            }
        }

        btnCadastrar.setOnClickListener {
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Realiza a chamada para o serviço de autenticação externo.
     */
    private fun fazerLoginNaApi(emailOuUsuario: String, senhaDigitada: String) {
        val requestBody = LoginRequest(email = emailOuUsuario, senha = senhaDigitada)

        RetrofitClient.instance.realizarLogin(requestBody).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!

                    // Salva os dados do usuário retornados pela API na sessão local
                    sessionManager.salvarSessao(
                        token = loginData.tokenAcesso,
                        id = loginData.usuario.id,
                        nome = loginData.usuario.nome,
                        email = loginData.usuario.email
                    )

                    // Inicia o processo de sincronização de dados após login bem-sucedido
                    val syncManager = SyncManager(this@MainLoginActivity)
                    syncManager.sincronizarTudo { sucesso ->
                        runOnUiThread {
                            if (sucesso) {
                                Toast.makeText(this@MainLoginActivity, "Dados sincronizados!", Toast.LENGTH_SHORT).show()
                            }
                            iniciarHome()
                        }
                    }
                } else {
                    Toast.makeText(this@MainLoginActivity, "Usuário ou senha incorretos", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Log.e("API_LOGIN", "Erro na tentativa de login", t)
                Toast.makeText(this@MainLoginActivity, "Erro de conexão com o servidor.", Toast.LENGTH_LONG).show()
            }
        })
    }

    /**
     * Finaliza a tela de login e abre a tela principal do aplicativo.
     */
    private fun iniciarHome() {
        val intent = Intent(this, MainHomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}
