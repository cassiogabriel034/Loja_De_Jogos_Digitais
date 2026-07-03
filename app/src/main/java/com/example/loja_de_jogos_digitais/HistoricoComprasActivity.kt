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

class HistoricoComprasActivity : BaseNavigationActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: HistoricoComprasAdapter
    private var listaTodasCompras = listOf<LocalCompra>()

    // 🌟 NOVO: Mapa para guardar a relação (ID do Jogo -> URL da Capa)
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

    private fun configurarRecyclerView() {
        val rvCompras = findViewById<RecyclerView>(R.id.rvCompras)
        rvCompras.layoutManager = LinearLayoutManager(this)

        // Inicializa o adapter passando a lista e o mapa vazios
        adapter = HistoricoComprasAdapter(emptyList(), emptyMap())
        rvCompras.adapter = adapter
    }

    // 🌟 ATUALIZADO: Puxa o histórico e cruza os dados com as capas da Biblioteca
    private fun carregarComprasEImagensDoBanco() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                // 1. Pega todas as compras
                listaTodasCompras = db.jogoDao().obterHistoricoCompras()

                // 2. Pega toda a biblioteca local para extrair as capas
                val biblioteca = db.jogoDao().obterBiblioteca()

                // 3. Monta o dicionário (ID do Jogo -> URL da Imagem)
                val mapaTemp = mutableMapOf<Int, String>()
                for (item in biblioteca) {
                    if (item.capaUrl.isNotEmpty()) {
                        mapaTemp[item.jogoFk] = item.capaUrl
                    }
                }
                mapaDeCapas = mapaTemp
            }
            // 4. Aplica os filtros e atualiza a tela
            aplicarFiltros()
        }
    }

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

    private fun atualizarVisualDosBotoesDeFiltro(botaoAtivo: TextView) {
        val todosBotoes = listOf(btnFiltroTodos, btnFiltroDebito, btnFiltroPix, btnFiltroCredito, btnFiltroBoleto)
        for (btn in todosBotoes) {
            if (btn == botaoAtivo) {
                btn.setBackgroundResource(R.drawable.bg_filtro_ativo)
            } else {
                btn.setBackgroundResource(R.drawable.bg_filtro_inativo)
            }
        }
    }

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

    private fun aplicarFiltros() {
        var listaFiltrada = listaTodasCompras

        if (filtroAtual != "TODAS") {
            listaFiltrada = listaFiltrada.filter { it.pagamento == filtroAtual }
        }

        if (textoBusca.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter {
                it.titulo.contains(textoBusca, ignoreCase = true)
            }
        }

        // 🌟 ATUALIZADO: Passa a lista filtrada E o mapa de capas para o Adapter!
        adapter.atualizarLista(listaFiltrada, mapaDeCapas)
    }
}