package com.example.loja_de_jogos_digitais

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loja_de_jogos_digitais.adapter.AvaliacaoAdapter
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.database.AppDatabase
import com.example.loja_de_jogos_digitais.database.SessionManager
import com.example.loja_de_jogos_digitais.database.SyncManager
import com.example.loja_de_jogos_digitais.model.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.loja_de_jogos_digitais.adapter.JogoDetalheGeneroAdapter

class JogoActivity : BaseNavigationActivity() {

    private lateinit var avaliacaoAdapter: AvaliacaoAdapter
    private var jogoAtual: Jogo? = null
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jogo)
        configurarMenuInferior()

        db = AppDatabase.getDatabase(this)

        val imgUsuarioHeader = findViewById<ImageView>(R.id.imgUsuarioHeader)
        val iconeUsuario = findViewById<ImageView>(R.id.icone_usuario)
        val intentParaConta = Intent(this, ContaActivity::class.java)

        imgUsuarioHeader.setOnClickListener { startActivity(intentParaConta) }
        iconeUsuario.setOnClickListener { startActivity(intentParaConta) }

        val jogoId = intent.getIntExtra("JOGO_ID", -1)

        if (jogoId != -1) {
            buscarDetalhesDoJogo(jogoId)
            verificarPermissaoDeAvaliacao(jogoId)
        } else {
            Toast.makeText(this, "Erro ao carregar o jogo", Toast.LENGTH_SHORT).show()
            finish()
        }

        configurarRecyclerViewAvaliacoes()

        findViewById<Button>(R.id.btn_comprar).setOnClickListener {
            jogoAtual?.let { abrirDialogCompra(it, isPresente = false) }
        }

        findViewById<Button>(R.id.btn_presentear).setOnClickListener {
            jogoAtual?.let { abrirDialogCompra(it, isPresente = true) }
        }

        configurarBotaoAvaliar(jogoId)
    }

    private fun configurarRecyclerViewAvaliacoes() {
        val rvAvaliacoes = findViewById<RecyclerView>(R.id.recyclerAvaliacoes)
        rvAvaliacoes.layoutManager = LinearLayoutManager(this)
        avaliacaoAdapter = AvaliacaoAdapter(emptyList())
        rvAvaliacoes.adapter = avaliacaoAdapter
    }

    private fun buscarDetalhesDoJogo(id: Int) {
        RetrofitClient.instance.getJogoDetalhes(id).enqueue(object : Callback<Jogo> {
            override fun onResponse(call: Call<Jogo>, response: Response<Jogo>) {
                if (response.isSuccessful && response.body() != null) {
                    jogoAtual = response.body()!!
                    preencherTela(jogoAtual!!)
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

        if (jogo.preco == 0.0) {
            txtPreco.text = "Grátis"
        } else {
            txtPreco.text = String.format("R$ %.2f", jogo.preco).replace(".", ",")
        }

        txtNotaGeral.text = "${jogo.mediaNotas ?: 0.0}/5"

        Glide.with(this).load(jogo.imagemBanner).centerCrop().into(imgJogo)

        val rvGeneros = findViewById<RecyclerView>(R.id.recycler_generos)
        rvGeneros.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvGeneros.adapter = JogoDetalheGeneroAdapter(jogo.generos ?: emptyList())
        avaliacaoAdapter.atualizarLista(jogo.avaliacoes ?: emptyList())
    }

    private fun verificarPermissaoDeAvaliacao(jogoId: Int) {
        val editAvaliacao = findViewById<EditText>(R.id.edit_avaliacao)
        val editNota = findViewById<EditText>(R.id.edit_nota_jogo)
        val btnEnviarAvaliacao = findViewById<Button>(R.id.btn_enviar_avaliacao)

        val bibliotecaLocal = db.jogoDao().obterBiblioteca()
        val possuiOJogo = bibliotecaLocal.any { it.jogoFk == jogoId }

        val avaliacoesLocais = db.jogoDao().obterMinhasAvaliacoes()
        val jaAvaliou = avaliacoesLocais.any { it.jogoFk == jogoId }

        if (!possuiOJogo) {
            editAvaliacao.isEnabled = false
            editAvaliacao.setText("Você só pode avaliar jogos que possui na sua biblioteca.")
            editNota.visibility = View.GONE
            btnEnviarAvaliacao.visibility = View.GONE
        } else if (jaAvaliou) {
            editAvaliacao.isEnabled = false
            editAvaliacao.setText("Você já avaliou este jogo.")
            editNota.visibility = View.GONE
            btnEnviarAvaliacao.visibility = View.GONE
        } else {
            editAvaliacao.isEnabled = true
            editAvaliacao.text.clear()
            editNota.visibility = View.VISIBLE
            btnEnviarAvaliacao.visibility = View.VISIBLE
        }
    }

    private fun configurarBotaoAvaliar(jogoId: Int) {
        val btnEnviar = findViewById<Button>(R.id.btn_enviar_avaliacao)
        val editAvaliacao = findViewById<EditText>(R.id.edit_avaliacao)
        val editNota = findViewById<EditText>(R.id.edit_nota_jogo)

        btnEnviar.setOnClickListener {
            val comentario = editAvaliacao.text.toString().trim()
            val notaString = editNota.text.toString().trim()

            if (comentario.isEmpty() || notaString.isEmpty()) {
                Toast.makeText(this, "Preencha a nota e o comentário.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val nota = notaString.toDoubleOrNull()
            if (nota == null || nota < 0 || nota > 5) {
                Toast.makeText(this, "A nota deve ser entre 0 e 5.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnEnviar.isEnabled = false
            btnEnviar.text = "ENVIANDO..."

            val sessionManager = SessionManager(this)
            val token = "Bearer ${sessionManager.obterToken()}"
            val request = AvaliacaoRequest(jogoId, nota, comentario)

            RetrofitClient.instance.enviarAvaliacao(token, request).enqueue(object : Callback<AvaliacaoResponse> {
                override fun onResponse(call: Call<AvaliacaoResponse>, response: Response<AvaliacaoResponse>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@JogoActivity, "Avaliação enviada!", Toast.LENGTH_SHORT).show()
                        val syncManager = SyncManager(this@JogoActivity)
                        syncManager.sincronizarAvaliacoes {
                            runOnUiThread {
                                verificarPermissaoDeAvaliacao(jogoId)
                                buscarDetalhesDoJogo(jogoId)
                            }
                        }
                    } else {
                        btnEnviar.isEnabled = true
                        btnEnviar.text = "ENVIAR"
                        Toast.makeText(this@JogoActivity, "Falha ao avaliar.", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<AvaliacaoResponse>, t: Throwable) {
                    btnEnviar.isEnabled = true
                    btnEnviar.text = "ENVIAR"
                    Toast.makeText(this@JogoActivity, "Erro de conexão.", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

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
        boxNomeJogador.visibility = if (isPresente) View.VISIBLE else View.GONE

        if (jogo.preco == 0.0) {
            btnPgGratis.visibility = View.VISIBLE
            metodoPagamentoSelecionado = "GRATIS"
            tvTotalCompra.text = "TOTAL: GRÁTIS"
            listOf(btnPgPix, btnPgCredito, btnPgBoleto).forEach { it.isEnabled = false; it.alpha = 0.3f }
        } else {
            btnPgGratis.visibility = View.GONE
            tvTotalCompra.text = String.format("TOTAL: R$ %.2f", jogo.preco).replace(".", ",")
            listOf(btnPgPix, btnPgCredito, btnPgBoleto).forEach { btn ->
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
                    tvTotalCompra.text = String.format("TOTAL: R$ %.2f", jogo.preco * qtd).replace(".", ",")
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnCancelarCompra.setOnClickListener { dialog.dismiss() }

        btnConfirmarCompra.setOnClickListener {
            val quantidade = editQuantidadeCompras.text.toString().toIntOrNull() ?: 1
            if (metodoPagamentoSelecionado.isEmpty()) {
                Toast.makeText(this, "Selecione uma forma de pagamento!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnConfirmarCompra.isEnabled = false
            btnConfirmarCompra.text = "PROCESSANDO..."

            val tokenHeader = "Bearer ${SessionManager(this).obterToken()}"

            if (isPresente) {
                val idAmigo = editNomeCompras.text.toString().toIntOrNull() ?: 1
                RetrofitClient.instance.comprarPresente(tokenHeader, CompraPresenteRequest(jogo.id, idAmigo, metodoPagamentoSelecionado, quantidade)).enqueue(object : Callback<CompraPresenteResponse> {
                    override fun onResponse(call: Call<CompraPresenteResponse>, response: Response<CompraPresenteResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@JogoActivity, response.body()?.mensagem, Toast.LENGTH_LONG).show()
                            sincronizarEFechar(dialog)
                        } else {
                            btnConfirmarCompra.isEnabled = true; btnConfirmarCompra.text = "COMPRAR"
                        }
                    }
                    override fun onFailure(call: Call<CompraPresenteResponse>, t: Throwable) { btnConfirmarCompra.isEnabled = true }
                })
            } else {
                RetrofitClient.instance.comprarJogo(tokenHeader, CompraRequest(jogo.id, metodoPagamentoSelecionado, quantidade)).enqueue(object : Callback<CompraResponse> {
                    override fun onResponse(call: Call<CompraResponse>, response: Response<CompraResponse>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@JogoActivity, response.body()?.mensagem, Toast.LENGTH_LONG).show()
                            sincronizarEFechar(dialog)
                        } else {
                            btnConfirmarCompra.isEnabled = true; btnConfirmarCompra.text = "COMPRAR"
                        }
                    }
                    override fun onFailure(call: Call<CompraResponse>, t: Throwable) { btnConfirmarCompra.isEnabled = true }
                })
            }
        }
        dialog.show()
    }

    private fun sincronizarEFechar(dialog: AlertDialog) {
        val syncManager = SyncManager(this)
        syncManager.sincronizarCompras {
            syncManager.sincronizarBiblioteca {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        dialog.dismiss()
                        Toast.makeText(this, "Biblioteca atualizada!", Toast.LENGTH_SHORT).show()
                        jogoAtual?.id?.let { verificarPermissaoDeAvaliacao(it) }
                    }
                }
            }
        }
    }
}