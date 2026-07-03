package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.loja_de_jogos_digitais.JogoActivity
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.model.Jogo

/**
 * Adaptador para exibir jogos em formato de carrossel horizontal na tela principal.
 */
class JogoCarrosselAdapter(private val listaJogos: List<Jogo>) :
    RecyclerView.Adapter<JogoCarrosselAdapter.JogoViewHolder>() {

    class JogoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitulo: TextView = itemView.findViewById(R.id.txtTituloJogo)
        val txtPreco: TextView = itemView.findViewById(R.id.txtPrecoJogo)
        val imgCapa: ImageView = itemView.findViewById(R.id.imgCapaJogo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JogoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_jogo_carrossel, parent, false)
        return JogoViewHolder(view)
    }

    override fun onBindViewHolder(holder: JogoViewHolder, position: Int) {
        val jogo = listaJogos[position]
        
        holder.txtTitulo.text = jogo.titulo
        val precoFormatado = if (jogo.preco == 0.0) "GRÁTIS" else String.format("R$ %.2f", jogo.preco)
        holder.txtPreco.text = precoFormatado

        Glide.with(holder.itemView.context)
            .load(jogo.imagemThumb)
            .centerCrop()
            .into(holder.imgCapa)

        // Torna o item inteiro clicável para entrar na tela do jogo
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", jogo.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listaJogos.size
}
