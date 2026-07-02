package com.example.loja_de_jogos_digitais.database

import android.content.Context
import com.example.loja_de_jogos_digitais.api.RetrofitClient
import com.example.loja_de_jogos_digitais.model.*
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SyncManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val sessionManager = SessionManager(context)

    // Token formatado para as requisições autenticadas
    private val tokenHeader: String
        get() = "Bearer ${sessionManager.obterToken() ?: ""}"

    fun sincronizarTudo(onCompletado: (Boolean) -> Unit = {}) {
        if (!sessionManager.estaLogado()) {
            onCompletado(false)
            return
        }
        sincronizarPerfil {
            sincronizarBiblioteca {
                sincronizarCompras {
                    sincronizarAvaliacoes {
                        onCompletado(true)
                    }
                }
            }
        }
    }

    fun sincronizarPerfil(onPronto: () -> Unit) {
        RetrofitClient.instance.getMeusDados(tokenHeader).enqueue(object : Callback<MeusDadosResponse> {
            override fun onResponse(call: Call<MeusDadosResponse>, response: Response<MeusDadosResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val dados = response.body()!!
                    val perfilLocal = LocalPerfil(
                        id = dados.id, nome = dados.nome, email = dados.email,
                        telefone = dados.telefone, localizacao = dados.localizacao, cpf = dados.cpf,
                        xp = dados.xp, nivel = dados.nivel, totalJogos = dados.totalJogos,
                        totalAvaliacoes = dados.totalAvaliacoes, totalCompras = dados.totalCompras
                    )
                    // Executa em thread separada para não travar a UI
                    Thread {
                        db.jogoDao().salvarPerfil(perfilLocal)
                        onPronto()
                    }.start()
                } else onPronto()
            }
            override fun onFailure(call: Call<MeusDadosResponse>, t: Throwable) { onPronto() }
        })
    }

    fun sincronizarBiblioteca(onPronto: () -> Unit) {
        RetrofitClient.instance.getBibliotecaSinc(tokenHeader).enqueue(object : Callback<SincronizarBibliotecaResponse> {
            override fun onResponse(call: Call<SincronizarBibliotecaResponse>, response: Response<SincronizarBibliotecaResponse>) {
                if (response.isSuccessful && response.body() != null) {

                    // Pegamos a lista que veio sem imagem
                    val itensBibliotecaApi = response.body()!!.biblioteca

                    Thread {
                        // Mapeia cada item buscando os detalhes do jogo na API
                        val listaLocal = itensBibliotecaApi.map { item ->
                            var urlCapaEncontrada = ""

                            try {
                                // 🌟 BUSCA EM TEMPO REAL: Chama a rota /jogos/{id} usando o jogoFk
                                // Usamos .execute() porque já estamos dentro de uma Thread secundária!
                                val respostaDetalheJogo = RetrofitClient.instance.getJogoDetalhes(item.jogoFk).execute()

                                if (respostaDetalheJogo.isSuccessful && respostaDetalheJogo.body() != null) {
                                    // Captura a propriedade 'imagem_thumb' que você descobriu no JSON
                                    urlCapaEncontrada = respostaDetalheJogo.body()!!.imagemThumb ?: ""
                                }
                            } catch (e: Exception) {
                                e.printStackTrace() // Caso o servidor caia ou dê timeout, evita fechar o app
                            }

                            // Cria o objeto final para o Room com a URL preenchida
                            LocalBiblioteca(
                                idBiblioteca = item.idBiblioteca,
                                jogoFk = item.jogoFk,
                                titulo = item.titulo,
                                preco = item.preco,
                                classificacaoIndicativa = item.classificacaoIndicativa,
                                dataAquisicao = item.dataAquisicao,
                                ultimaSessao = "Sem Registros",
                                capaUrl = urlCapaEncontrada // 🌟 Agora ela não estará mais vazia!
                            )
                        }

                        // Salva a lista completa e atualizada no SQLite do celular
                        db.jogoDao().salvarBiblioteca(listaLocal)
                        onPronto()
                    }.start()

                } else onPronto()
            }
            override fun onFailure(call: Call<SincronizarBibliotecaResponse>, t: Throwable) { onPronto() }
        })
    }
    fun sincronizarCompras(onPronto: () -> Unit) {
        RetrofitClient.instance.getComprasSinc(tokenHeader).enqueue(object : Callback<SincronizarComprasResponse> {
            override fun onResponse(call: Call<SincronizarComprasResponse>, response: Response<SincronizarComprasResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val listaLocal = response.body()!!.compras.map {
                        LocalCompra(it.idCompra, it.jogoFk, it.titulo, it.dataCompra, it.valorTotal, it.quantia, it.pagamento, it.statusDevolucao, it.dataSolicitacaoDevolucao)
                    }
                    Thread {
                        db.jogoDao().salvarHistoricoCompras(listaLocal)
                        onPronto()
                    }.start()
                } else onPronto()
            }
            override fun onFailure(call: Call<SincronizarComprasResponse>, t: Throwable) { onPronto() }
        })
    }

    fun sincronizarAvaliacoes(onPronto: () -> Unit) {
        RetrofitClient.instance.getAvaliacoesSinc(tokenHeader).enqueue(object : Callback<SincronizarAvaliacoesResponse> {
            override fun onResponse(call: Call<SincronizarAvaliacoesResponse>, response: Response<SincronizarAvaliacoesResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val listaLocal = response.body()!!.avaliacoes.map {
                        LocalAvaliacao(it.idAvaliacao, it.jogoFk, it.titulo, it.nota, it.comentario, it.dataAvaliacao)
                    }
                    Thread {
                        db.jogoDao().salvarMinhasAvaliacoes(listaLocal)
                        onPronto()
                    }.start()
                } else onPronto()
            }
            override fun onFailure(call: Call<SincronizarAvaliacoesResponse>, t: Throwable) { onPronto() }
        })
    }
}