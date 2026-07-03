package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.adapter.JogoBuscaAdapter
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.model.RespostaBuscaJogos
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity responsável pela busca de jogos.
 * Permite filtrar o catálogo por nome e visualizar os resultados em uma lista.
 */
class BuscaActivity : BaseNavigationActivity() {

    private lateinit var adapter: JogoBuscaAdapter
    private lateinit var editBusca: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busca)
        
        configurarMenuInferior()
        inicializarComponentes()
        configurarAcoes()

        // Carregamento inicial: exibe todos os jogos disponíveis
        realizarBusca(null)
    }

    /**
     * Inicializa os componentes da interface e configura o RecyclerView.
     */
    private fun inicializarComponentes() {
        editBusca = findViewById(R.id.edit_busca)
        val rvJogos = findViewById<RecyclerView>(R.id.rvJogos)

        // Configuração do Adapter com lista inicial vazia
        adapter = JogoBuscaAdapter(emptyList())
        rvJogos.layoutManager = LinearLayoutManager(this)
        rvJogos.adapter = adapter
    }

    /**
     * Define os listeners de clique para os botões de busca, limpeza e perfil.
     */
    private fun configurarAcoes() {
        // Redirecionamento para a tela de conta
        findViewById<ImageView>(R.id.icone_usuario).setOnClickListener {
            startActivity(Intent(this, ContaActivity::class.java))
        }

        // Botão para limpar o campo de busca e resetar os resultados
        findViewById<ImageView>(R.id.icone_fecha).setOnClickListener {
            editBusca.text.clear()
            realizarBusca(null)
        }

        // Botão de lupa para disparar a pesquisa com o termo digitado
        findViewById<ImageView>(R.id.iconSearch).setOnClickListener {
            val termo = editBusca.text.toString().trim()
            realizarBusca(if (termo.isEmpty()) null else termo)
        }
    }

    /**
     * Realiza a requisição de busca à API.
     * @param termo O texto a ser pesquisado. Se nulo, retorna a listagem geral.
     */
    private fun realizarBusca(termo: String?) {
        RetrofitClient.instance.buscarJogos(termo).enqueue(object : Callback<RespostaBuscaJogos> {
            override fun onResponse(call: Call<RespostaBuscaJogos>, response: Response<RespostaBuscaJogos>) {
                if (response.isSuccessful) {
                    // Extrai a lista de jogos da resposta e atualiza o adaptador
                    val jogos = response.body()?.jogos ?: emptyList()
                    adapter.atualizarLista(jogos)
                }
            }

            override fun onFailure(call: Call<RespostaBuscaJogos>, t: Throwable) {
                Log.e("API_SEARCH", "Erro na comunicação com o serviço de busca", t)
            }
        })
    }
}
