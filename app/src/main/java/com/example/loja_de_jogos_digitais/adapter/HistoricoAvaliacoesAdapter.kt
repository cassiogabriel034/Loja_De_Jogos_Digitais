package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.JogoActivity
import com.example.loja_de_jogos_digitais.database.LocalAvaliacao
import com.example.loja_de_jogos_digitais.R

/**
 * Adaptador para exibir o histórico de avaliações pessoais do usuário.
 * Reutiliza o layout de item de avaliação, adaptando-o para mostrar o título do jogo.
 */
class HistoricoAvaliacoesAdapter(
    private val listaAvaliacoes: List<LocalAvaliacao>
) : RecyclerView.Adapter<HistoricoAvaliacoesAdapter.HistoricoViewHolder>() {

    class HistoricoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTituloJogo: TextView = view.findViewById(R.id.view_nome_avaliacao)
        val txtSubnome: TextView = view.findViewById(R.id.view_subnome_avaliacao)
        val txtData: TextView = view.findViewById(R.id.data_avaliacao)
        val txtNota: TextView = view.findViewById(R.id.view_nota_avaliacao)
        val txtComentario: TextView = view.findViewById(R.id.view_comentario_avaliacao)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoricoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_avaliacao, parent, false)
        return HistoricoViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoricoViewHolder, position: Int) {
        val avaliacao = listaAvaliacoes[position]

        holder.txtSubnome.visibility = View.GONE
        holder.txtTituloJogo.text = avaliacao.titulo
        holder.txtData.text = avaliacao.dataAvaliacao
        holder.txtNota.text = avaliacao.nota.toString()
        holder.txtComentario.text = avaliacao.comentario

        // Navegação para a tela do jogo ao clicar no título
        holder.txtTituloJogo.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", avaliacao.jogoFk)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listaAvaliacoes.size
}
