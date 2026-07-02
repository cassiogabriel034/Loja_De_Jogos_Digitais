package com.example.loja_de_jogos_digitais.adapter

import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.model.JogoBibliotecaUI
import com.example.loja_de_jogos_digitais.R

class BibliotecaAdapter(
    private val listaJogos: List<JogoBibliotecaUI>,
    private val onPlayClick: (JogoBibliotecaUI) -> Unit
) : RecyclerView.Adapter<BibliotecaAdapter.BibliotecaViewHolder>() {

    class BibliotecaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTituloJogo: TextView = view.findViewById(R.id.tvTituloJogo)
        val imgCapaJogo: ImageView = view.findViewById(R.id.imgCapaJogo)
        val viewDataSessao: TextView = view.findViewById(R.id.view_data_sessao)
        val viewNumeroCopias: TextView = view.findViewById(R.id.view_numero_copias)
        val btnPlayJogo: ImageView = view.findViewById(R.id.btnPlayJogo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BibliotecaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_jogo_biblioteca, parent, false)
        return BibliotecaViewHolder(view)
    }

    override fun onBindViewHolder(holder: BibliotecaViewHolder, position: Int) {
        val jogo = listaJogos[position]

        holder.tvTituloJogo.text = jogo.titulo
        holder.viewDataSessao.text = jogo.ultimaSessao
        holder.viewNumeroCopias.text = jogo.numeroCopias.toString().padStart(2, '0')

        // Usando o Glide para carregar a imagem com suporte offline!
        Glide.with(holder.itemView.context)
            .load(jogo.capaUrl) // O link que veio da API / Banco Local
            .placeholder(android.R.color.darker_gray) // Cor enquanto está baixando
            .error(android.R.color.darker_gray) // Cor caso dê erro no download
            .diskCacheStrategy(DiskCacheStrategy.ALL) // O SEGREDO DO OFFLINE: Salva a imagem no cache do celular
            .into(holder.imgCapaJogo)

        holder.btnPlayJogo.setOnClickListener {
            onPlayClick(jogo)
        }
    }

    override fun getItemCount(): Int = listaJogos.size
}