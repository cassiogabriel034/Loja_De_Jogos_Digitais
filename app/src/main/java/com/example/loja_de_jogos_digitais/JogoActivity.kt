package com.example.loja_de_jogos_digitais

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loja_de_jogos_digitais.adapter.AvaliacaoAdapter
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.database.SessionManager
import com.example.loja_de_jogos_digitais.database.SyncManager
import com.example.loja_de_jogos_digitais.model.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.loja_de_jogos_digitais.adapter.JogoDetalheGeneroAdapter

class JogoActivity : AppCompatActivity() {

    private lateinit var avaliacaoAdapter: AvaliacaoAdapter
    private var jogoAtual: Jogo? = null // Guardamos o jogo carregado para usar no Dialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jogo)

        // Suas configurações de Header e Menu...
        val imgUsuarioHeader = findViewById<ImageView>(R.id.imgUsuarioHeader)
        val iconeUsuario = findViewById<ImageView>(R.id.icone_usuario)
        val intentParaConta = Intent(this, ContaActivity::class.java)

        imgUsuarioHeader.setOnClickListener { startActivity(intentParaConta) }
        iconeUsuario.setOnClickListener { startActivity(intentParaConta) }

        val jogoId = intent.getIntExtra("JOGO_ID", -1)

        if (jogoId != -1) {
            buscarDetalhesDoJogo(jogoId)
        } else {
            Toast.makeText(this, "Erro ao carregar o jogo", Toast.LENGTH_SHORT).show()
            finish()
        }

        configurarRecyclerViewAvaliacoes()

        // CONEXÃO DOS BOTÕES DE COMPRA E PRESENTE AQUI:
        findViewById<Button>(R.id.btn_comprar).setOnClickListener {
            jogoAtual?.let { abrirDialogCompra(it, isPresente = false) }
        }

        findViewById<Button>(R.id.btn_presentear).setOnClickListener {
            jogoAtual?.let { abrirDialogCompra(it, isPresente = true) }
        }
    }

    private fun configurarRecyclerViewAvaliacoes() {
        val rvAvaliacoes = findViewById<RecyclerView>(R.id.recyclerAvaliacoes)
        rvAvaliacoes.layoutManager = LinearLayoutManager(this)
        avaliacaoAdapter = AvaliacaoAdapter(emptyList<Avaliacao>())
        rvAvaliacoes.adapter = avaliacaoAdapter
    }

    private fun buscarDetalhesDoJogo(id: Int) {
        RetrofitClient.instance.getJogoDetalhes(id).enqueue(object : Callback<Jogo> {
            override fun onResponse(call: Call<Jogo>, response: Response<Jogo>) {
                if (response.isSuccessful && response.body() != null) {
                    jogoAtual = response.body()!! // Salva globalmente
                    preencherTela(jogoAtual!!)
                } else {
                    Toast.makeText(this@JogoActivity, "Jogo não encontrado", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<Jogo>, t: Throwable) {
                Log.e("API_JOGO", "Erro ao buscar detalhes: ", t)
            }
        })
    }

    private fun preencherTela(jogo: Jogo) {
        val txtTituloHeader = findViewById<TextView>(R.id.txtTituloHeader)
        val imgJogo = findViewById<ImageView>(R.id.view_imagem_jogo)
        val txtDescricao = findViewById<TextView>(R.id.view_descricao)
        val txtLancamento = findViewById<TextView>(R.id.view_lancamento)
        val txtDesenvolvedora = findViewById<TextView>(R.id.view_criadores)
        val txtPublicadora = findViewById<TextView>(R.id.view_publicadora)
        val txtPreco = findViewById<TextView>(R.id.view_preco_jogo)
        val txtTituloAnalise = findViewById<TextView>(R.id.view_titulo_jogo)
        val txtNotaGeral = findViewById<TextView>(R.id.view_nota_jogo)

        txtTituloHeader.text = jogo.titulo
        txtDescricao.text = jogo.descricao
        txtLancamento.text = jogo.dataLancamento
        txtDesenvolvedora.text = jogo.equipeDev
        txtPublicadora.text = jogo.publicadora
        txtTituloAnalise.text = jogo.titulo

        // Verifica se é grátis para mudar o texto
        if (jogo.preco == 0.0) {
            txtPreco.text = "Grátis"
        } else {
            txtPreco.text = String.format("R$ %.2f", jogo.preco).replace(".", ",")
        }

        txtNotaGeral.text = "${jogo.mediaNotas ?: 0.0}/5"

        Glide.with(this).load(jogo.imagemBanner).centerCrop().into(imgJogo)

        val rvGeneros = findViewById<RecyclerView>(R.id.recycler_generos)
        rvGeneros.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvGeneros.adapter = JogoDetalheGeneroAdapter(jogo.generos ?: emptyList<Genero>())
        avaliacaoAdapter.atualizarLista(jogo.avaliacoes ?: emptyList<Avaliacao>())
    }

    // =========================================================================
    // LÓGICA DO DIALOG DE COMPRAS
    // =========================================================================

    private fun abrirDialogCompra(jogo: Jogo, isPresente: Boolean) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_comprar, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val boxNomeJogador = dialogView.findViewById<LinearLayout>(R.id.boxNomeJogador)
        val editNomeCompras = dialogView.findViewById<EditText>(R.id.edit_nome_compras)
        val editQuantidadeCompras = dialogView.findViewById<EditText>(R.id.edit_quantidade_compras)
        val tvTotalCompra = dialogView.findViewById<TextView>(R.id.tvTotalCompra)
        val btnCancelarCompra = dialogView.findViewById<Button>(R.id.btnCancelarCompra)
        val btnConfirmarCompra = dialogView.findViewById<Button>(R.id.btnConfirmarCompra)

        val btnPgGratis = dialogView.findViewById<Button>(R.id.btnPgGratis)
        val btnPgPix = dialogView.findViewById<Button>(R.id.btnPgPix)
        val btnPgCredito = dialogView.findViewById<Button>(R.id.btnPgCredito)
        val btnPgBoleto = dialogView.findViewById<Button>(R.id.btnPgBoleto)

        var metodoPagamentoSelecionado = ""

        // 1. Regra UI: Esconder Box de Nome caso NÃO seja presente
        boxNomeJogador.visibility = if (isPresente) View.VISIBLE else View.GONE

        // 2. Regra UI: Jogo Grátis (Preço == 0)
        if (jogo.preco == 0.0) {
            btnPgGratis.visibility = View.VISIBLE
            metodoPagamentoSelecionado = "GRATIS"
            tvTotalCompra.text = "TOTAL: GRÁTIS"

            val botoesPagos = listOf(btnPgPix, btnPgCredito, btnPgBoleto)
            botoesPagos.forEach {
                it.isEnabled = false
                it.alpha = 0.3f
            }
        } else {
            btnPgGratis.visibility = View.GONE
            tvTotalCompra.text = String.format("TOTAL: R$ %.2f", jogo.preco).replace(".", ",")

            val botoesPagos = listOf(btnPgPix, btnPgCredito, btnPgBoleto)
            botoesPagos.forEach { btn ->
                btn.setOnClickListener {
                    metodoPagamentoSelecionado = (it as Button).text.toString().uppercase()
                    Toast.makeText(this, "Pagamento: $metodoPagamentoSelecionado", Toast.LENGTH_SHORT).show()
                }
            }
        }

        editQuantidadeCompras.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (jogo.preco > 0.0) {
                    val qtd = s?.toString()?.toIntOrNull() ?: 1
                    val total = jogo.preco * qtd
                    tvTotalCompra.text = String.format("TOTAL: R$ %.2f", total).replace(".", ",")
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnCancelarCompra.setOnClickListener { dialog.dismiss() }

        btnConfirmarCompra.setOnClickListener {
            val quantidadeStr = editQuantidadeCompras.text.toString()
            val quantidade = if (quantidadeStr.isNotEmpty()) quantidadeStr.toInt() else 1

            if (metodoPagamentoSelecionado.isEmpty()) {
                Toast.makeText(this, "Selecione uma forma de pagamento!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sessionManager = SessionManager(this)
            val tokenHeader = "Bearer ${sessionManager.obterToken()}"

            btnConfirmarCompra.isEnabled = false
            btnConfirmarCompra.text = "PROCESSANDO..."

            if (isPresente) {
                // Tenta converter o texto para Int (para testes na API), se falhar usa o ID 1
                val idAmigo = editNomeCompras.text.toString().toIntOrNull() ?: 1
                val request = CompraPresenteRequest(jogo.id, idAmigo, metodoPagamentoSelecionado, quantidade)

                RetrofitClient.instance.comprarPresente(tokenHeader, request).enqueue(object : Callback<CompraPresenteResponse> {
                    override fun onResponse(call: Call<CompraPresenteResponse>, response: Response<CompraPresenteResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@JogoActivity, response.body()?.mensagem, Toast.LENGTH_LONG).show()
                            sincronizarEFechar(dialog)
                        } else {
                            btnConfirmarCompra.isEnabled = true
                            btnConfirmarCompra.text = "COMPRAR"
                            Toast.makeText(this@JogoActivity, "Falha ao presentear.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<CompraPresenteResponse>, t: Throwable) {
                        Toast.makeText(this@JogoActivity, "Erro de conexão.", Toast.LENGTH_SHORT).show()
                    }
                })
            } else {
                val request = CompraRequest(jogo.id, metodoPagamentoSelecionado, quantidade)

                RetrofitClient.instance.comprarJogo(tokenHeader, request).enqueue(object : Callback<CompraResponse> {
                    override fun onResponse(call: Call<CompraResponse>, response: Response<CompraResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@JogoActivity, response.body()?.mensagem, Toast.LENGTH_LONG).show()
                            sincronizarEFechar(dialog)
                        } else {
                            btnConfirmarCompra.isEnabled = true
                            btnConfirmarCompra.text = "COMPRAR"
                            Toast.makeText(this@JogoActivity, "Falha na compra.", Toast.LENGTH_SHORT).show()
                        }
                    }
                    override fun onFailure(call: Call<CompraResponse>, t: Throwable) {
                        Toast.makeText(this@JogoActivity, "Erro de conexão.", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        dialog.show()
    }

    private fun sincronizarEFechar(dialog: AlertDialog) {
        val syncManager = SyncManager(this)

        // 1. Sincroniza o Histórico de Compras primeiro
        syncManager.sincronizarCompras {

            // 2. Quando as compras terminarem, sincroniza a Biblioteca
            syncManager.sincronizarBiblioteca {

                // 3. Volta para a Thread principal da Interface (UI) para fechar o popup
                runOnUiThread {
                    // Segurança: Só tenta fechar o dialog se a tela do jogo ainda estiver aberta
                    if (!isFinishing && !isDestroyed) {
                        dialog.dismiss()
                        Toast.makeText(this, "Tudo pronto! Seu banco de dados foi atualizado.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}