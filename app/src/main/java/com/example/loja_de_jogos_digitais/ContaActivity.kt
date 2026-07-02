package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.loja_de_jogos_digitais.database.SessionManager
import com.example.loja_de_jogos_digitais.database.AppDatabase
import com.example.loja_de_jogos_digitais.database.SyncManager

class ContaActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var database: AppDatabase
    private lateinit var syncManager: SyncManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conta)

        sessionManager = SessionManager(this)
        database = AppDatabase.getDatabase(this)
        syncManager = SyncManager(this)

        // Força uma sincronização em background ao entrar na tela para atualizar contadores de forma transparente
        syncManager.sincronizarTudo {
            runOnUiThread { carregarDadosDoBancoLocal() }
        }

        configurarComponentesInterface()
        configurarNavegacaoInferior()
    }

    override fun onResume() {
        super.onResume()
        carregarDadosDoBancoLocal()
    }

    private fun carregarDadosDoBancoLocal() {
        val usuarioId = sessionManager.obterUsuarioId()

        Thread {
            val perfil = database.jogoDao().obterPerfil(usuarioId)

            runOnUiThread {
                if (perfil != null) {
                    // ID do XML possui erro de digitação original "view_mome_usuario", mapeado exatamente igual
                    findViewById<TextView>(R.id.view_mome_usuario).text = perfil.nome
                    findViewById<TextView>(R.id.view_email_usuario).text = perfil.email
                    findViewById<TextView>(R.id.view_nivel_usr).text = perfil.nivel.toString()

                    findViewById<TextView>(R.id.view_num_jogos).text = perfil.totalJogos.toString()
                    findViewById<TextView>(R.id.view_num_avaliacoes).text = perfil.totalAvaliacoes.toString()
                    findViewById<TextView>(R.id.view_num_compras).text = perfil.totalCompras.toString()
                } else {
                    // Fallback de segurança usando dados básicos salvos na SharedPreferences do Login
                    findViewById<TextView>(R.id.view_mome_usuario).text = sessionManager.obterUsuarioNome()
                    findViewById<TextView>(R.id.view_email_usuario).text = sessionManager.obterUsuarioEmail()
                }
            }
        }.start()
    }

    private fun configurarComponentesInterface() {
        // Navegação para Minha Biblioteca
        findViewById<ConstraintLayout>(R.id.btn_biblioteca).setOnClickListener {
            val intent = Intent(this, BibliotecaActivity::class.java)
            startActivity(intent)
        }

        // Navegação para Histórico de Compras
        findViewById<ConstraintLayout>(R.id.btn_compras).setOnClickListener {
            val intent = Intent(this, HistoricoComprasActivity::class.java)
            startActivity(intent)
        }

        // Navegação para Minhas Avaliações
        findViewById<ConstraintLayout>(R.id.btn_avaliacoes).setOnClickListener {
            val intent = Intent(this, HistoricoAvaliacoesActivity::class.java)
            startActivity(intent)
        }

        // Navegação para Detalhes do Usuário/Perfil
        findViewById<ConstraintLayout>(R.id.btn_usuario).setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java)
            startActivity(intent)
        }

        // Ação de Logout do Aplicativo
        findViewById<ConstraintLayout>(R.id.btn_sair).setOnClickListener {
            Thread {
                // Limpa o cache do SQLite para segurança dos dados do usuário
                database.jogoDao().limparBiblioteca()
                sessionManager.encerrarSessao()

                runOnUiThread {
                    Toast.makeText(this, "Sessão encerrada com sucesso", Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, MainLoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            }.start()
        }
    }

    private fun configurarNavegacaoInferior() {
        findViewById<ImageView>(R.id.icone_compras).setOnClickListener {
            startActivity(Intent(this, MainHomeActivity::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.icone_biblioteca).setOnClickListener {
            Toast.makeText(this, "Navegando para Biblioteca", Toast.LENGTH_SHORT).show()
        }

        findViewById<ImageView>(R.id.icone_compras).setOnClickListener {
            val intent = Intent(this, HistoricoComprasActivity::class.java)
            startActivity(intent)
        }

        findViewById<ImageView>(R.id.icone_avaliacoes).setOnClickListener {
            val intent = Intent(this, HistoricoAvaliacoesActivity::class.java)
            startActivity(intent)
        }

        // Altera opacidade ou estado para mostrar que a aba atual é a de perfil
        findViewById<ImageView>(R.id.icone_usuario).alpha = 1.0f
    }
}