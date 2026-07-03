package com.example.loja_de_jogos_digitais.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.model.Genero

/**
 * Adaptador para exibir os gêneros de um jogo na tela de detalhes.
 * Utiliza um layout de chip ou tag para listar as categorias vinculadas ao título.
 */
class JogoDetalheGeneroAdapter(private val generos: List<Genero>) : RecyclerView.Adapter<JogoDetalheGeneroAdapter.ViewHolder>() {

    /**
     * ViewHolder que representa o item de gênero. 
     * Neste caso, o layout inflado já é o próprio TextView.
     */
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtGenero = view as TextView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Infla o layout individual para cada gênero na lista
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genero, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Atribui o nome do gênero ao TextView do item
        holder.txtGenero.text = generos[position].genero
    }

    override fun getItemCount() = generos.size
}
