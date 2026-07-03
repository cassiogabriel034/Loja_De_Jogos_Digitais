package com.example.loja_de_jogos_digitais

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import com.example.loja_de_jogos_digitais.model.*
import com.example.loja_de_jogos_digitais.adapter.*
import com.example.loja_de_jogos_digitais.database.*

// Imports de Coroutines essenciais salvos aqui:
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class BibliotecaActivity : BaseNavigationActivity() {

    private val listaExibicaoUI = mutableListOf<JogoBibliotecaUI>()
    private lateinit var adapter: BibliotecaAdapter
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_biblioteca)
        configurarMenuInferior()

        // Inicializa o seu banco de dados real
        db = AppDatabase.getDatabase(this)

        val rvJogosBiblioteca = findViewById<RecyclerView>(R.id.rvJogosBiblioteca)
        rvJogosBiblioteca.layoutManager = LinearLayoutManager(this)

        adapter = BibliotecaAdapter(listaExibicaoUI) { jogoClicado ->
            executarJogo(jogoClicado)
        }
        rvJogosBiblioteca.adapter = adapter

        // Busca os dados assim que a tela abre
        carregarDadosDoBanco()
    }

    private fun carregarDadosDoBanco() {
        lifecycleScope.launch {

            // Restaurada a busca real dentro do seu Room Database
            val copiasDoBanco = withContext(Dispatchers.IO) {
                db.jogoDao().obterBiblioteca()
            }

            listaExibicaoUI.clear()

            // Agrupa os jogos pelo nome do título (matemática para contar cópias)
            val jogosAgrupados = copiasDoBanco.groupBy { it.titulo }

            for ((titulo, copiasDoMesmoJogo) in jogosAgrupados) {

                val primeiraCopia = copiasDoMesmoJogo.first()

                // Pega a sessão mais recente salva no banco, ou exibe "Sem Registros"
                val ultimaSessaoRecente = copiasDoMesmoJogo.map { it.ultimaSessao }
                    .firstOrNull { it != "Sem Registros" } ?: "Sem Registros"

                listaExibicaoUI.add(
                    JogoBibliotecaUI(
                        titulo = titulo,
                        capaUrl = primeiraCopia.capaUrl,
                        ultimaSessao = ultimaSessaoRecente,
                        numeroCopias = copiasDoMesmoJogo.size,
                        copiasVinculadas = copiasDoMesmoJogo
                    )
                )
            }

            // Notifica o adapter que os dados chegaram e devem ir para a tela
            adapter.notifyDataSetChanged()
        }
    }

    // 🌟 CORRIGIDO: De "ejecutarJogo" para "executarJogo"
    private fun executarJogo(jogo: JogoBibliotecaUI) {
        val dataFormatada = gerarDataSessaoAtual()

        // 1. Atualiza visualmente na tela na mesma hora
        jogo.ultimaSessao = dataFormatada
        adapter.notifyDataSetChanged()

        // 2. Salva no seu BANCO DE DADOS LOCAL permanentemente
        lifecycleScope.launch(Dispatchers.IO) {
            jogo.copiasVinculadas.forEach { copiaLocal ->
                db.jogoDao().atualizarSessao(copiaLocal.idBiblioteca, dataFormatada)
            }
        }
    }

    private fun gerarDataSessaoAtual(): String {
        val calendar = Calendar.getInstance()
        val dia = calendar.get(Calendar.DAY_OF_MONTH).toString().padStart(2, '0')
        val anoSimplificado = SimpleDateFormat("yy", Locale.getDefault()).format(calendar.time)

        val mesAbreviado = SimpleDateFormat("MMM", Locale("pt", "BR"))
            .format(calendar.time)
            .replace(".", "")
            .replaceFirstChar { it.uppercase() }

        return "$dia De $mesAbreviado/$anoSimplificado"
    }
}