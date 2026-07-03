package com.example.loja_de_jogos_digitais

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.model.CadastroRequest
import com.example.loja_de_jogos_digitais.model.CadastroResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity responsável pelo registro de novos usuários no sistema.
 * Coleta informações pessoais e envia para validação e persistência no servidor.
 */
class CadastroActivity : AppCompatActivity() {

    private lateinit var editNome: EditText
    private lateinit var editEmail: EditText
    private lateinit var editSenha: EditText
    private lateinit var editTelefone: EditText
    private lateinit var editCpf: EditText
    private lateinit var editPais: EditText
    private lateinit var btnCadastrarConfirmar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        inicializarComponentes()

        btnCadastrarConfirmar.setOnClickListener {
            processarCadastro()
        }
    }

    /**
     * Mapeia os campos de entrada e botões do layout XML.
     */
    private fun inicializarComponentes() {
        editNome = findViewById(R.id.txtNome)
        editEmail = findViewById(R.id.edit_email)
        editSenha = findViewById(R.id.edit_senha_c)
        editTelefone = findViewById(R.id.edit_telefone)
        editCpf = findViewById(R.id.edit_cpf)
        editPais = findViewById(R.id.edit_pais)
        btnCadastrarConfirmar = findViewById(R.id.btnCadastrarConfirmar)
    }

    /**
     * Valida os campos preenchidos e inicia a chamada para a API de cadastro.
     */
    private fun processarCadastro() {
        val nome = editNome.text.toString().trim()
        val email = editEmail.text.toString().trim()
        val senha = editSenha.text.toString().trim()
        val telefone = editTelefone.text.toString().trim()
        val cpf = editCpf.text.toString().trim()
        val pais = editPais.text.toString().trim()

        // Validação de campos obrigatórios
        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || cpf.isEmpty()) {
            Toast.makeText(this, "Nome, Email, Senha e CPF são obrigatórios!", Toast.LENGTH_SHORT).show()
            return
        }

        val request = CadastroRequest(
            nome = nome,
            senha = senha,
            email = email,
            telefone = telefone,
            localizacao = pais,
            cpf = cpf
        )

        executarChamadaApi(request)
    }

    /**
     * Realiza a comunicação assíncrona com o servidor para criar a nova conta.
     */
    private fun executarChamadaApi(request: CadastroRequest) {
        RetrofitClient.instance.realizarCadastro(request).enqueue(object : Callback<CadastroResponse> {
            override fun onResponse(call: Call<CadastroResponse>, response: Response<CadastroResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@CadastroActivity, "Conta criada com sucesso!", Toast.LENGTH_LONG).show()
                    // Retorna para a tela de login após o sucesso
                    finish()
                } else {
                    val erro = response.errorBody()?.string()
                    Log.e("API_CADASTRO", "Falha no cadastro: $erro")
                    Toast.makeText(this@CadastroActivity, "Erro: E-mail ou CPF já cadastrado.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<CadastroResponse>, t: Throwable) {
                Log.e("API_CADASTRO", "Erro de conexão", t)
                Toast.makeText(this@CadastroActivity, "Erro de comunicação com o servidor.", Toast.LENGTH_LONG).show()
            }
        })
    }
}
