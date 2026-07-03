package com.example.loja_de_jogos_digitais

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.adapter.HistoricoAvaliacoesAdapter
import com.example.loja_de_jogos_digitais.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity que exibe o histórico de avaliações feitas pelo usuário.
 * Recupera as notas e comentários salvos localmente e os apresenta em uma lista.
 */
class HistoricoAvaliacoesActivity : BaseNavigationActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_avaliacoes)

        db = AppDatabase.getDatabase(this)
        
        inicializarComponentes()
        carregarAvaliacoes()
        configurarMenuInferior()
    }

    /**
     * Configura o RecyclerView para exibição da lista de avaliações.
     */
    private fun inicializarComponentes() {
        recycler = findViewById(R.id.recyclerMinhasAvaliacoes)
        recycler.layoutManager = LinearLayoutManager(this)
    }

    /**
     * Recupera as avaliações do banco de dados Room de forma assíncrona.
     */
    private fun carregarAvaliacoes() {
        lifecycleScope.launch {
            val avaliacoes = withContext(Dispatchers.IO) {
                db.jogoDao().obterMinhasAvaliacoes()
            }

            if (avaliacoes.isEmpty()) {
                Toast.makeText(this@HistoricoAvaliacoesActivity, "Você ainda não avaliou nenhum jogo.", Toast.LENGTH_SHORT).show()
            }

            // Define o adaptador com os dados recuperados
            val adapter = HistoricoAvaliacoesAdapter(avaliacoes)
            recycler.adapter = adapter
        }
    }
}
