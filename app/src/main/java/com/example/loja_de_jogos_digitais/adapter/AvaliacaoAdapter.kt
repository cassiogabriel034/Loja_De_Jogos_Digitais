package com.example.loja_de_jogos_digitais.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.R // Import do R adicionado
import com.example.loja_de_jogos_digitais.model.Avaliacao

class AvaliacaoAdapter(private var avaliacoes: List<Avaliacao>) : RecyclerView.Adapter<AvaliacaoAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtNome: TextView = view.findViewById(R.id.view_nome_avaliacao)
        val txtNota: TextView = view.findViewById(R.id.view_nota_avaliacao)
        val txtComentario: TextView = view.findViewById(R.id.view_comentario_avaliacao)
        val txtData: TextView = view.findViewById(R.id.data_avaliacao)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_avaliacao, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val av = avaliacoes[position]

        // Usando os novos nomes em camelCase do Model
        holder.txtNome.text = av.jogadorNome
        holder.txtNota.text = av.nota.toString()
        holder.txtComentario.text = av.comentario
        holder.txtData.text = av.dataAvaliacao
    }

    override fun getItemCount() = avaliacoes.size

    fun atualizarLista(novaLista: List<Avaliacao>) {
        avaliacoes = novaLista
        notifyDataSetChanged()
    }
}