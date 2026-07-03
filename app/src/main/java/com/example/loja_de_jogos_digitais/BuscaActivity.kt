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

class BuscaActivity : BaseNavigationActivity() {

    private lateinit var adapter: JogoBuscaAdapter
    private lateinit var editBusca: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busca) // O nome do seu XML
        configurarMenuInferior()

        val iconeUsuario = findViewById<ImageView>(R.id.icone_usuario)

        iconeUsuario.setOnClickListener {
            val intentParaConta = Intent(this, ContaActivity::class.java)
            startActivity(intentParaConta)
        }

        editBusca = findViewById(R.id.edit_busca)
        val iconSearch = findViewById<ImageView>(R.id.iconSearch)
        val iconeFecha = findViewById<ImageView>(R.id.icone_fecha)
        val rvJogos = findViewById<RecyclerView>(R.id.rvJogos)

        // Prepara a lista vazia
        adapter = JogoBuscaAdapter(emptyList())
        rvJogos.layoutManager = LinearLayoutManager(this)
        rvJogos.adapter = adapter

        // Ao abrir a tela, puxa todos os jogos (passando null)
        realizarBusca(null)

        // Ao clicar no X, limpa o texto e busca tudo novamente
        iconeFecha.setOnClickListener {
            editBusca.text.clear()
            realizarBusca(null)
        }

        // Ao clicar na lupa, pesquisa o que está digitado
        iconSearch.setOnClickListener {
            val termo = editBusca.text.toString()
            realizarBusca(termo)
        }
    }

    private fun realizarBusca(termo: String?) {
        RetrofitClient.instance.buscarJogos(termo).enqueue(object : Callback<RespostaBuscaJogos> {
            override fun onResponse(call: Call<RespostaBuscaJogos>, response: Response<RespostaBuscaJogos>) {
                if (response.isSuccessful) {
                    // Acessamos a lista 'jogos' dentro do corpo da resposta
                    val jogos = response.body()?.jogos ?: emptyList()
                    adapter.atualizarLista(jogos)
                }
            }

            override fun onFailure(call: Call<RespostaBuscaJogos>, t: Throwable) {
                Log.e("API_SEARCH", "Erro ao buscar jogos: ", t)
            }
        })
    }
}