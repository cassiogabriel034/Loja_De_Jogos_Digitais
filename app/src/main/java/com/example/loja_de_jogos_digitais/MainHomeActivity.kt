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
import android.content.Intent // Adicione isso lá no topo junto com os outros imports, se não tiver.
import com.example.loja_de_jogos_digitais.adapter.JogoCarrosselAdapter

// 👇 ADICIONE ESTA LINHA AQUI 👇
import com.example.loja_de_jogos_digitais.model.Jogo

import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
class MainHomeActivity : BaseNavigationActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_store)
        configurarMenuInferior()

        // Adicione dentro do onCreate() da MainHomeActivity

        val btnPerfil = findViewById<ImageView>(R.id.btn_Perfil)
        val menuPerfilFixo = findViewById<ImageView>(R.id.icone_usuario)

        val intentParaConta = Intent(this, ContaActivity::class.java)

        // Clique no logo do usuário no topo
        btnPerfil.setOnClickListener {
            startActivity(intentParaConta)
        }

        // Clique no ícone de usuário no menu inferior
        menuPerfilFixo.setOnClickListener {
            startActivity(intentParaConta)
        }

        configurarBusca()

        // Chamadas reais para a sua API!
        carregarBannerRecomendado()
        carregarMaisAvaliados()
        carregarMaisVendidos()
    }

    private fun configurarBusca() {
        val txtBusca = findViewById<EditText>(R.id.txtBusca)
        txtBusca.isFocusable = false
        txtBusca.isClickable = true

        txtBusca.setOnClickListener {
            // 1. Criamos a "intenção" de sair desta tela (this) e ir para a tela de busca (SearchActivity)
            val intent = Intent(this, BuscaActivity::class.java)

            // 2. Damos a ordem para o Android iniciar a nova tela
            startActivity(intent)
        }}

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
                        // Substitua 'GameActivity' pelo nome real da sua tela de jogo
                        val intent = Intent(this@MainHomeActivity, JogoActivity::class.java)
                        intent.putExtra("JOGO_ID", jogoDestaque.id) // Passando o ID na bagagem!
                        startActivity(intent)
                }
            }
            }
            override fun onFailure(call: Call<List<Jogo>>, t: Throwable) {
                Log.e("API_STORE", "Erro banner: ", t)
            }
        })
    }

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
                Log.e("API_STORE", "Erro avaliados: ", t)
            }
        })
    }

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
                Log.e("API_STORE", "Erro vendidos: ", t)
            }
        })
    }

}