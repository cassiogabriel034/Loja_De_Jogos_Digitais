package com.example.loja_de_jogos_digitais.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.R

/**
 * Adaptador para exibição de uma lista simples de gêneros (strings).
 * Utilizado geralmente em resultados de busca ou filtros.
 */
class GeneroAdapter(private val generos: List<String>) : RecyclerView.Adapter<GeneroAdapter.GeneroViewHolder>() {

    /**
     * ViewHolder que contém a referência para o campo de texto do gênero.
     */
    class GeneroViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtGenero: TextView = view.findViewById(R.id.tvGeneroBusca)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GeneroViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genero_busca, parent, false)
        return GeneroViewHolder(view)
    }

    override fun onBindViewHolder(holder: GeneroViewHolder, position: Int) {
        holder.txtGenero.text = generos[position]
    }

    override fun getItemCount() = generos.size
}
