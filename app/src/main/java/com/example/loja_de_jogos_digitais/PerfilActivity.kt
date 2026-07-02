package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loja_de_jogos_digitais.database.AppDatabase
import com.example.loja_de_jogos_digitais.database.SessionManager

class PerfilActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        // Inicializa o banco de dados e gerenciador de sessão
        db = AppDatabase.getDatabase(this)
        sessionManager = SessionManager(this)

        carregarDadosPerfil()
        configurarBotoes()
        configurarMenuInferior()
    }

    private fun carregarDadosPerfil() {
        val usuarioId = sessionManager.obterUsuarioId()

        // Verifica se há um usuário válido logado
        if (usuarioId != -1) {
            val perfil = db.jogoDao().obterPerfil(usuarioId)

            if (perfil != null) {
                // Preenche os campos da tela com os dados salvos no Room
                findViewById<TextView>(R.id.view_nivel_usr).text = perfil.nivel.toString()
                findViewById<TextView>(R.id.view_nome_perfil).text = perfil.nome
                findViewById<TextView>(R.id.view_email_perfil).text = perfil.email
                findViewById<TextView>(R.id.view_telefone_perfil).text = perfil.telefone
                findViewById<TextView>(R.id.view_localizacao_perfil).text = perfil.localizacao
                findViewById<TextView>(R.id.view_cpf_perfil).text = perfil.cpf
            } else {
                Toast.makeText(this, "Perfil não encontrado. Sincronize os dados.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Erro de sessão. Faça login novamente.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarBotoes() {
        val btnApagarConta = findViewById<Button>(R.id.btnApagarConta)

        btnApagarConta.setOnClickListener {
            // Como ainda não temos a rota da API para apagar, deixamos um aviso
            Toast.makeText(this, "Função de apagar conta em desenvolvimento.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarMenuInferior() {
        val bottomNav = findViewById<LinearLayout>(R.id.bottomNavigationGroup)

        // Botão Biblioteca
        bottomNav.findViewById<android.view.View>(R.id.icone_biblioteca)?.setOnClickListener {
            startActivity(Intent(this, BibliotecaActivity::class.java))
            finish()
        }

        // Botão Avaliações
        bottomNav.findViewById<android.view.View>(R.id.icone_avaliacoes)?.setOnClickListener {
            startActivity(Intent(this, HistoricoAvaliacoesActivity::class.java))
            finish()
        }

        // Botão Perfil/Usuário (Já estamos nela, então não faz nada)
        bottomNav.findViewById<android.view.View>(R.id.icone_usuario)?.setOnClickListener {
            // Nada a fazer
        }
    }
}