package com.example.loja_de_jogos_digitais.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.model.Avaliacao

/**
 * Adaptador para exibir a lista de avaliações de um jogo específico.
 * Mapeia os dados de feedback dos usuários para os componentes visuais.
 */
class AvaliacaoAdapter(private var avaliacoes: List<Avaliacao>) : RecyclerView.Adapter<AvaliacaoAdapter.ViewHolder>() {

    /**
     * ViewHolder que referencia os elementos de texto da avaliação.
     */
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

        holder.txtNome.text = av.jogadorNome
        holder.txtNota.text = av.nota.toString()
        holder.txtComentario.text = av.comentario
        holder.txtData.text = av.dataAvaliacao
    }

    override fun getItemCount() = avaliacoes.size

    /**
     * Atualiza a lista interna de avaliações e refresh na interface.
     */
    fun atualizarLista(novaLista: List<Avaliacao>) {
        avaliacoes = novaLista
        notifyDataSetChanged()
    }
}
