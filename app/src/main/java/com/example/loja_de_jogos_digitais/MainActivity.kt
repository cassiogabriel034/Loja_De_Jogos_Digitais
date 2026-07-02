package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    // Declaração das variáveis para os componentes da tela
    private lateinit var editUsuario: EditText
    private lateinit var editSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnCadastrar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Certifique-se de que o nome do arquivo XML aqui está correto (ex: activity_main ou main_login)
        setContentView(R.layout.activity_main_login)

        // 1. Vinculando as variáveis aos IDs do XML
        editUsuario = findViewById(R.id.edit_usuario)
        editSenha = findViewById(R.id.edit_senha_l)
        btnEntrar = findViewById(R.id.btnEntrar)
        btnCadastrar = findViewById(R.id.btnCadastrar)

        // 2. Lógica do botão ENTRAR
        btnEntrar.setOnClickListener {
            val emailOuUsuario = editUsuario.text.toString().trim()
            val senha = editSenha.text.toString().trim()

            // Validação simples para não enviar dados vazios para a API
            if (emailOuUsuario.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Por favor, preencha usuário e senha.", Toast.LENGTH_SHORT).show()
            } else {
                // Chamada da função que vai conectar com a API
                fazerLoginNaApi(emailOuUsuario, senha)
            }
        }

        // 3. Lógica do botão CADASTRAR-SE
        btnCadastrar.setOnClickListener {
            // Navega para a tela de Cadastro (CadastroActivity)
            val intent = Intent(this, CadastroActivity::class.java)
            startActivity(intent)
        }
    }

    private fun fazerLoginNaApi(email: String, senha: String) {
        // TODO: Aqui entrará a lógica do Retrofit que vai bater na rota POST /auth/login
        // Por enquanto, apenas exibimos um aviso na tela para testar o clique
        Toast.makeText(this, "Tentando logar com: $email", Toast.LENGTH_SHORT).show()
    }
}