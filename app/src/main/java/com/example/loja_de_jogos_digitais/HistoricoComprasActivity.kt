package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.adapter.HistoricoComprasAdapter
import com.example.loja_de_jogos_digitais.database.AppDatabase
import com.example.loja_de_jogos_digitais.database.LocalCompra
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Activity que exibe o histórico de transações/compras do usuário.
 * Permite a filtragem por método de pagamento e pesquisa por título do jogo.
 */
class HistoricoComprasActivity : BaseNavigationActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: HistoricoComprasAdapter
    private var listaTodasCompras = listOf<LocalCompra>()

    // Relacionamento de ID do jogo com URL da capa para exibição na lista
    private var mapaDeCapas = mapOf<Int, String>()

    private var filtroAtual = "TODAS"
    private var textoBusca = ""

    private lateinit var btnFiltroTodos: TextView
    private lateinit var btnFiltroDebito: TextView
    private lateinit var btnFiltroPix: TextView
    private lateinit var btnFiltroCredito: TextView
    private lateinit var btnFiltroBoleto: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_compras)

        db = AppDatabase.getDatabase(this)

        configurarRecyclerView()
        configurarBotoesFiltro()
        configurarBusca()
        configurarMenuInferior()
        carregarComprasEImagensDoBanco()
    }

    /**
     * Prepara a lista de compras para exibição.
     */
    private fun configurarRecyclerView() {
        val rvCompras = findViewById<RecyclerView>(R.id.rvCompras)
        rvCompras.layoutManager = LinearLayoutManager(this)
        adapter = HistoricoComprasAdapter(emptyList(), emptyMap())
        rvCompras.adapter = adapter
    }

    /**
     * Recupera o histórico de compras e as capas dos jogos correspondentes
     * do banco de dados local.
     */
    private fun carregarComprasEImagensDoBanco() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                // Recupera todas as compras registradas
                listaTodasCompras = db.jogoDao().obterHistoricoCompras()

                // Cruza dados com a biblioteca para obter URLs das imagens
                val biblioteca = db.jogoDao().obterBiblioteca()
                val mapaTemp = mutableMapOf<Int, String>()
                for (item in biblioteca) {
                    if (item.capaUrl.isNotEmpty()) {
                        mapaTemp[item.jogoFk] = item.capaUrl
                    }
                }
                mapaDeCapas = mapaTemp
            }
            aplicarFiltros()
        }
    }

    /**
     * Configura os botões de filtro rápido por tipo de pagamento.
     */
    private fun configurarBotoesFiltro() {
        btnFiltroTodos = findViewById(R.id.filtro_todos)
        btnFiltroDebito = findViewById(R.id.filtro_debito)
        btnFiltroPix = findViewById(R.id.filtro_pix)
        btnFiltroCredito = findViewById(R.id.filtro_credito)
        btnFiltroBoleto = findViewById(R.id.filtro_boleto)

        val mapaFiltros = mapOf(
            btnFiltroTodos to "TODAS",
            btnFiltroDebito to "DEBITO",
            btnFiltroPix to "PIX",
            btnFiltroCredito to "CREDITO",
            btnFiltroBoleto to "BOLETO"
        )

        for ((botao, valorFiltro) in mapaFiltros) {
            botao.setOnClickListener {
                filtroAtual = valorFiltro
                atualizarVisualDosBotoesDeFiltro(botao)
                aplicarFiltros()
            }
        }
    }

    /**
     * Altera a aparência dos botões de filtro para indicar qual está ativo.
     */
    private fun atualizarVisualDosBotoesDeFiltro(botaoAtivo: TextView) {
        val todosBotoes = listOf(btnFiltroTodos, btnFiltroDebito, btnFiltroPix, btnFiltroCredito, btnFiltroBoleto)
        for (btn in todosBotoes) {
            btn.setBackgroundResource(if (btn == botaoAtivo) R.drawable.bg_filtro_ativo else R.drawable.bg_filtro_inativo)
        }
    }

    /**
     * Configura o campo de entrada de texto para filtragem dinâmica por nome do jogo.
     */
    private fun configurarBusca() {
        val editBusca = findViewById<EditText>(R.id.edit_busca_compra)
        val btnLimparBusca = findViewById<ImageView>(R.id.icone_fecha)

        editBusca.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                textoBusca = s.toString().trim()
                aplicarFiltros()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        btnLimparBusca.setOnClickListener { editBusca.text.clear() }
    }

    /**
     * Combina os filtros de pagamento e texto para atualizar a lista exibida no RecyclerView.
     */
    private fun aplicarFiltros() {
        var listaFiltrada = listaTodasCompras

        // Filtro por método de pagamento
        if (filtroAtual != "TODAS") {
            listaFiltrada = listaFiltrada.filter { it.pagamento == filtroAtual }
        }

        // Filtro por termo de busca
        if (textoBusca.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter {
                it.titulo.contains(textoBusca, ignoreCase = true)
            }
        }

        adapter.atualizarLista(listaFiltrada, mapaDeCapas)
    }
}
