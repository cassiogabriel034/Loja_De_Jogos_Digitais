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

class MainLoginActivity : AppCompatActivity() {

    // 1. Declarando o sessionManager aqui em cima para o onCreate conseguir enxergar!
    private lateinit var sessionManager: SessionManager

    // Declaração das variáveis para os componentes da tela
    private lateinit var editUsuario: EditText
    private lateinit var editSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnCadastrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 2. Inicializando o sessionManager ANTES de usar
        sessionManager = SessionManager(this)

        // VERIFICAÇÃO DE SESSÃO: Se já estiver logado, vai direto para a Loja
        if (sessionManager.estaLogado()) {
            // 3. Arrumado para MainHomeActivity (o nome real da sua tela de loja)
            val intent = Intent(this, MainHomeActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_main_login)

        editUsuario = findViewById(R.id.edit_usuario)
        editSenha = findViewById(R.id.edit_senha_l)
        btnEntrar = findViewById(R.id.btnEntrar)
        btnCadastrar = findViewById(R.id.btnCadastrar)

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

    private fun fazerLoginNaApi(emailOuUsuario: String, senhaDigitada: String) {
        val requestBody = LoginRequest(email = emailOuUsuario, senha = senhaDigitada)

        RetrofitClient.instance.realizarLogin(requestBody).enqueue(object : Callback<LoginResponse> {

            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val loginData = response.body()!!

                    // 4. Arrumado o this@LoginActivity para this@MainLoginActivity
                    val manager = SessionManager(this@MainLoginActivity)
                    manager.salvarSessao(
                        token = loginData.tokenAcesso,
                        id = loginData.usuario.id,
                        nome = loginData.usuario.nome,
                        email = loginData.usuario.email
                    )

                    val syncManager = SyncManager(this@MainLoginActivity)
                    syncManager.sincronizarTudo { sucesso ->
                        runOnUiThread {
                            if (sucesso) {
                                Toast.makeText(this@MainLoginActivity, "Dados sincronizados!", Toast.LENGTH_SHORT).show()
                            }
                            // 5. Redirecionando para a MainHomeActivity
                            val intent = Intent(this@MainLoginActivity, MainHomeActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                } else {
                    Toast.makeText(this@MainLoginActivity, "Usuário ou senha incorretos", Toast.LENGTH_SHORT).show()
                }
            } // 6. ESSA CHAVE ESTAVA FALTANDO! Ela fecha a função onResponse.

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Log.e("API_LOGIN", "FALHA CRÍTICA DE CONEXÃO!", t)
                Toast.makeText(this@MainLoginActivity, "Erro de ligação.", Toast.LENGTH_LONG).show()
            }
        })
    }
}