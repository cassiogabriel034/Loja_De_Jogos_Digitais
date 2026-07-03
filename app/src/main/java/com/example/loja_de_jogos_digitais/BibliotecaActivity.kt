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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity que exibe a coleção de jogos adquiridos pelo usuário.
 * Gerencia o agrupamento de cópias do mesmo título e o registro de tempo de jogo (sessão).
 */
class BibliotecaActivity : BaseNavigationActivity() {

    private val listaExibicaoUI = mutableListOf<JogoBibliotecaUI>()
    private lateinit var adapter: BibliotecaAdapter
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_biblioteca)
        
        db = AppDatabase.getDatabase(this)
        
        configurarMenuInferior()
        inicializarRecyclerView()
        carregarDadosDoBanco()
    }

    /**
     * Configura o RecyclerView e o adaptador para a listagem de jogos da biblioteca.
     */
    private fun inicializarRecyclerView() {
        val rvJogosBiblioteca = findViewById<RecyclerView>(R.id.rvJogosBiblioteca)
        rvJogosBiblioteca.layoutManager = LinearLayoutManager(this)

        adapter = BibliotecaAdapter(listaExibicaoUI) { jogoClicado ->
            executarJogo(jogoClicado)
        }
        rvJogosBiblioteca.adapter = adapter
    }

    /**
     * Busca as cópias de jogos no banco de dados local e as agrupa para exibição na UI.
     */
    private fun carregarDadosDoBanco() {
        lifecycleScope.launch {
            // Consulta as entradas da biblioteca em uma thread de IO
            val copiasDoBanco = withContext(Dispatchers.IO) {
                db.jogoDao().obterBiblioteca()
            }

            listaExibicaoUI.clear()

            // Agrupa múltiplas cópias do mesmo jogo para mostrar um contador na interface
            val jogosAgrupados = copiasDoBanco.groupBy { it.titulo }

            for ((titulo, copiasDoMesmoJogo) in jogosAgrupados) {
                val primeiraCopia = copiasDoMesmoJogo.first()

                // Identifica a data da última vez que qualquer cópia deste título foi "executada"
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

            // Atualiza a lista na tela
            adapter.notifyDataSetChanged()
        }
    }

    /**
     * Simula a execução de um jogo, atualizando a data da última sessão.
     * @param jogo Objeto que representa o título sendo executado.
     */
    private fun executarJogo(jogo: JogoBibliotecaUI) {
        val dataFormatada = gerarDataSessaoAtual()

        // Atualização imediata na interface
        jogo.ultimaSessao = dataFormatada
        adapter.notifyDataSetChanged()

        // Persistência da nova data de sessão para todas as cópias vinculadas ao título
        lifecycleScope.launch(Dispatchers.IO) {
            jogo.copiasVinculadas.forEach { copiaLocal ->
                db.jogoDao().atualizarSessao(copiaLocal.idBiblioteca, dataFormatada)
            }
        }
    }

    /**
     * Gera uma string formatada com a data atual (ex: 25 De Out/23).
     */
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
