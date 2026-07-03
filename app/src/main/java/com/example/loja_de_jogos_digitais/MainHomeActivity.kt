package com.example.loja_de_jogos_digitais

import android.os.Bundle
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import android.content.Intent
import com.example.loja_de_jogos_digitais.adapter.JogoCarrosselAdapter
import com.example.loja_de_jogos_digitais.model.Jogo
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

/**
 * Activity principal que representa a loja (Home).
 * Exibe banners de recomendação, jogos mais avaliados e mais vendidos.
 * Estende BaseNavigationActivity para herdar a funcionalidade do menu inferior.
 */
class MainHomeActivity : BaseNavigationActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_store)
        
        configurarMenuInferior()
        inicializarComponentesPerfil()
        configurarBusca()

        // Carregamento inicial de dados via API
        carregarBannerRecomendado()
        carregarMaisAvaliados()
        carregarMaisVendidos()
    }

    /**
     * Configura os atalhos para a tela de conta/perfil localizados no topo e no menu.
     */
    private fun inicializarComponentesPerfil() {
        val btnPerfil = findViewById<ImageView>(R.id.btn_Perfil)
        val menuPerfilFixo = findViewById<ImageView>(R.id.icone_usuario)
        val intentParaConta = Intent(this, ContaActivity::class.java)

        btnPerfil.setOnClickListener {
            startActivity(intentParaConta)
        }

        menuPerfilFixo.setOnClickListener {
            startActivity(intentParaConta)
        }
    }

    /**
     * Prepara o campo de busca para funcionar como um botão de redirecionamento 
     * para a activity de pesquisa detalhada.
     */
    private fun configurarBusca() {
        val txtBusca = findViewById<EditText>(R.id.txtBusca)
        txtBusca.isFocusable = false
        txtBusca.isClickable = true

        txtBusca.setOnClickListener {
            val intent = Intent(this, BuscaActivity::class.java)
            startActivity(intent)
        }
    }

    /**
     * Busca o jogo em destaque recomendado para o usuário e exibe no banner principal.
     */
    private fun carregarBannerRecomendado() {
        RetrofitClient.instance.getJogosRecomendados(1).enqueue(object : Callback<List<Jogo>> {
            override fun onResponse(call: Call<List<Jogo>>, response: Response<List<Jogo>>) {
                if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                    val jogoDestaque = response.body()!![0]
                    val imgRecomendacao = findViewById<ImageView>(R.id.imgRecomendacao)

                    Glide.with(this@MainHomeActivity)
                        .load(jogoDestaque.imagemBanner)
                        .centerCrop()
                        .into(imgRecomendacao)

                    imgRecomendacao.setOnClickListener {
                        val intent = Intent(this@MainHomeActivity, JogoActivity::class.java)
                        intent.putExtra("JOGO_ID", jogoDestaque.id)
                        startActivity(intent)
                    }
                }
            }
            override fun onFailure(call: Call<List<Jogo>>, t: Throwable) {
                Log.e("API_STORE", "Falha ao carregar banner de recomendação", t)
            }
        })
    }

    /**
     * Busca e popula a lista de jogos com as melhores avaliações.
     */
    private fun carregarMaisAvaliados() {
        RetrofitClient.instance.getJogosMaisAvaliados().enqueue(object : Callback<List<Jogo>> {
            override fun onResponse(call: Call<List<Jogo>>, response: Response<List<Jogo>>) {
                if (response.isSuccessful) {
                    val jogos = response.body() ?: emptyList()
                    val rvAvaliados = findViewById<RecyclerView>(R.id.rvMaisAvaliados)
                    rvAvaliados.layoutManager = LinearLayoutManager(this@MainHomeActivity, LinearLayoutManager.HORIZONTAL, false)
                    rvAvaliados.adapter = JogoCarrosselAdapter(jogos)
                }
            }
            override fun onFailure(call: Call<List<Jogo>>, t: Throwable) {
                Log.e("API_STORE", "Falha ao carregar jogos mais avaliados", t)
            }
        })
    }

    /**
     * Busca e popula a lista de jogos com maior volume de vendas.
     */
    private fun carregarMaisVendidos() {
        RetrofitClient.instance.getJogosMaisVendidos().enqueue(object : Callback<List<Jogo>> {
            override fun onResponse(call: Call<List<Jogo>>, response: Response<List<Jogo>>) {
                if (response.isSuccessful) {
                    val jogos = response.body() ?: emptyList()
                    val rvVendidos = findViewById<RecyclerView>(R.id.rvMaisVendidos)
                    rvVendidos.layoutManager = LinearLayoutManager(this@MainHomeActivity, LinearLayoutManager.HORIZONTAL, false)
                    rvVendidos.adapter = JogoCarrosselAdapter(jogos)
                }
            }
            override fun onFailure(call: Call<List<Jogo>>, t: Throwable) {
                Log.e("API_STORE", "Falha ao carregar jogos mais vendidos", t)
            }
        })
    }
}
