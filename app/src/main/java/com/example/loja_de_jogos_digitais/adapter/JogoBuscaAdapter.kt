package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loja_de_jogos_digitais.JogoActivity
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.model.Jogo

/**
 * Adaptador para a lista de resultados da busca de jogos.
 * Gerencia a exibição de miniaturas, títulos, preços e categorias dos jogos encontrados.
 */
class JogoBuscaAdapter(private var listaJogos: List<Jogo>) : RecyclerView.Adapter<JogoBuscaAdapter.JogoBuscaViewHolder>() {

    /**
     * ViewHolder que mapeia os componentes visuais do item de busca.
     */
    class JogoBuscaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgJogo: ImageView = itemView.findViewById(R.id.view_imagem_jogo)
        val txtTitulo: TextView = itemView.findViewById(R.id.view_titulo)
        val txtNota: TextView = itemView.findViewById(R.id.view_nota_geral)
        val txtData: TextView = itemView.findViewById(R.id.equipe)
        val txtPreco: TextView = itemView.findViewById(R.id.view_preco)
        val rvGeneros: RecyclerView = itemView.findViewById(R.id.rvGeneros)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JogoBuscaViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jogo_busca, parent, false)
        return JogoBuscaViewHolder(view)
    }

    override fun onBindViewHolder(holder: JogoBuscaViewHolder, position: Int) {
        val jogo = listaJogos[position]

        holder.txtTitulo.text = jogo.titulo
        holder.txtNota.text = jogo.mediaNotas?.toString() ?: "N/A"
        holder.txtData.text = jogo.dataLancamento ?: "Data Indisponível"

        val precoFormatado = if (jogo.preco == 0.0) "GRÁTIS" else String.format("R$ %.2f", jogo.preco)
        holder.txtPreco.text = precoFormatado

        // Carregamento da imagem de miniatura (Thumbnail)
        Glide.with(holder.itemView.context)
            .load(jogo.imagemThumb)
            .centerCrop()
            .into(holder.imgJogo)

        // Configuração do RecyclerView interno para exibir os gêneros do jogo
        if (!jogo.generos.isNullOrEmpty()) {
            holder.rvGeneros.layoutManager = LinearLayoutManager(holder.itemView.context, LinearLayoutManager.HORIZONTAL, false)
            val listaDeNomesDosGeneros = jogo.generos.map { it.genero }
            holder.rvGeneros.adapter = GeneroAdapter(listaDeNomesDosGeneros)
        }

        // Listener para abrir a tela de detalhes do jogo selecionado
        val clickListener = View.OnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", jogo.id)
            context.startActivity(intent)
        }

        holder.imgJogo.setOnClickListener(clickListener)
        holder.txtTitulo.setOnClickListener(clickListener)
    }

    override fun getItemCount() = listaJogos.size

    /**
     * Atualiza a lista de jogos exibida após um filtro ou nova busca.
     */
    fun atualizarLista(novaLista: List<Jogo>) {
        listaJogos = novaLista
        notifyDataSetChanged()
    }
}
