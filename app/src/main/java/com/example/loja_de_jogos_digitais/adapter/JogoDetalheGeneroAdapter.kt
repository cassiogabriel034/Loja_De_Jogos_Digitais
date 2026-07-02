package com.example.loja_de_jogos_digitais.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.model.Genero // Ajuste se necessário

class JogoDetalheGeneroAdapter(private val generos: List<Genero>) : RecyclerView.Adapter<JogoDetalheGeneroAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        // No item_genero.xml, a raiz já é o próprio TextView
        val txtGenero = view as TextView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genero, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.txtGenero.text = generos[position].genero
    }

    override fun getItemCount() = generos.size
}