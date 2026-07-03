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

// 🌟 AGORA HERDA DA NOSSA BASE CLASS MAGNÍFICA
class HistoricoAvaliacoesActivity : BaseNavigationActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_avaliacoes)

        db = AppDatabase.getDatabase(this)
        recycler = findViewById(R.id.recyclerMinhasAvaliacoes)
        recycler.layoutManager = LinearLayoutManager(this)

        carregarAvaliacoes()

        // 🌟 CHAMA O MENU INFERIOR AQUI
        configurarMenuInferior()
    }

    private fun carregarAvaliacoes() {
        lifecycleScope.launch {
            // Busca as avaliações no banco de dados local em segundo plano
            val avaliacoes = withContext(Dispatchers.IO) {
                db.jogoDao().obterMinhasAvaliacoes()
            }

            if (avaliacoes.isEmpty()) {
                Toast.makeText(this@HistoricoAvaliacoesActivity, "Nenhuma avaliação encontrada.", Toast.LENGTH_SHORT).show()
            }

            // Envia os dados para o Adapter construir a lista
            val adapter = HistoricoAvaliacoesAdapter(avaliacoes)
            recycler.adapter = adapter
        }
    }
}