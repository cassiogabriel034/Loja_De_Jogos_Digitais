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

class CadastroActivity : AppCompatActivity() {

    // Declaração dos componentes da interface
    private lateinit var editNome: EditText
    private lateinit var editEmail: EditText
    private lateinit var editSenha: EditText
    private lateinit var editTelefone: EditText
    private lateinit var editCpf: EditText
    private lateinit var editPais: EditText
    private lateinit var btnCadastrarConfirmar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Certifique-se de que o nome aqui corresponde ao nome do seu ficheiro XML de layout
        setContentView(R.layout.activity_cadastro)

        // 1. Vinculando as variáveis aos IDs do XML
        editNome = findViewById(R.id.txtNome)
        editEmail = findViewById(R.id.edit_email)
        editSenha = findViewById(R.id.edit_senha_c)
        editTelefone = findViewById(R.id.edit_telefone)
        editCpf = findViewById(R.id.edit_cpf)
        editPais = findViewById(R.id.edit_pais)
        btnCadastrarConfirmar = findViewById(R.id.btnCadastrarConfirmar)

        // 2. Ação do botão
        btnCadastrarConfirmar.setOnClickListener {
            fazerCadastro()
        }
    }

    private fun fazerCadastro() {
        val nome = editNome.text.toString().trim()
        val email = editEmail.text.toString().trim()
        val senha = editSenha.text.toString().trim()
        val telefone = editTelefone.text.toString().trim()
        val cpf = editCpf.text.toString().trim()
        val pais = editPais.text.toString().trim() // No BD isso vai para 'localizacao'

        // Validação básica para evitar spam vazio na API
        if (nome.isEmpty() || email.isEmpty() || senha.isEmpty() || cpf.isEmpty()) {
            Toast.makeText(this, "Nome, Email, Senha e CPF são obrigatórios!", Toast.LENGTH_SHORT).show()
            return
        }

        // Monta o pedido JSON
        val request = CadastroRequest(
            nome = nome,
            senha = senha,
            email = email,
            telefone = telefone,
            localizacao = pais,
            cpf = cpf
        )

        // Envia para o Backend
        RetrofitClient.instance.realizarCadastro(request).enqueue(object : Callback<CadastroResponse> {
            override fun onResponse(call: Call<CadastroResponse>, response: Response<CadastroResponse>) {
                if (response.isSuccessful) {
                    // SUCESSO!
                    Toast.makeText(this@CadastroActivity, "Conta criada com sucesso!", Toast.LENGTH_LONG).show()

                    // Fecha a tela de cadastro e volta automaticamente para a tela de Login
                    finish()
                } else {
                    // ERRO DO SERVIDOR (ex: CPF ou Email já existe)
                    val erro = response.errorBody()?.string()
                    Log.e("API_CADASTRO", "Erro: ${response.code()} | Detalhes: $erro")
                    Toast.makeText(this@CadastroActivity, "Erro: E-mail ou CPF já cadastrado.", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<CadastroResponse>, t: Throwable) {
                // ERRO DE REDE
                Log.e("API_CADASTRO", "Falha crítica", t)
                Toast.makeText(this@CadastroActivity, "Erro de ligação com o servidor.", Toast.LENGTH_LONG).show()
            }
        })
    }
}