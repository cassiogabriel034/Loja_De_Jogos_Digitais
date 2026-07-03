package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent // 🌟 IMPORT PARA NAVEGAÇÃO
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.loja_de_jogos_digitais.JogoActivity // 🌟 IMPORT DA TELA DE JOGO
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.database.LocalCompra

class HistoricoComprasAdapter(
    private var listaCompras: List<LocalCompra>,
    private var mapaCapas: Map<Int, String>
) : RecyclerView.Adapter<HistoricoComprasAdapter.CompraViewHolder>() {

    class CompraViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitulo: TextView = view.findViewById(R.id.view_titulo)
        val tvPreco: TextView = view.findViewById(R.id.view_preco)
        val tvDataCompra: TextView = view.findViewById(R.id.view_compra_data)
        val tvNumCopias: TextView = view.findViewById(R.id.view_num_copias)
        val tvPagamento: TextView = view.findViewById(R.id.tvTipoPagamento)
        val imgCapa: ImageView = view.findViewById(R.id.view_imagem_jogo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompraViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_compra, parent, false)
        return CompraViewHolder(view)
    }

    override fun onBindViewHolder(holder: CompraViewHolder, position: Int) {
        val compra = listaCompras[position]
        holder.tvTitulo.text = compra.titulo

        if (compra.valorTotal == 0.0 || compra.pagamento == "GRATIS") {
            holder.tvPreco.text = "Grátis"
        } else {
            holder.tvPreco.text = String.format("R$ %.2f", compra.valorTotal).replace(".", ",")
        }

        holder.tvDataCompra.text = compra.dataCompra
        holder.tvNumCopias.text = compra.quantia.toString().padStart(2, '0')
        holder.tvPagamento.text = compra.pagamento

        val capaUrl = mapaCapas[compra.jogoFk]
        if (!capaUrl.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(capaUrl)
                .centerCrop()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(android.R.color.darker_gray)
                .into(holder.imgCapa)
        } else {
            holder.imgCapa.setImageResource(android.R.color.darker_gray)
        }

        // 🌟 NOVO: AÇÃO DE CLIQUE NA IMAGEM
        holder.imgCapa.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", compra.jogoFk) // Envia o ID do jogo para a JogoActivity
            context.startActivity(intent)
        }

        // Dica de UX: Também podemos deixar o título clicável para facilitar para o usuário!
        holder.tvTitulo.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", compra.jogoFk)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listaCompras.size

    fun atualizarLista(novaLista: List<LocalCompra>, novoMapa: Map<Int, String>) {
        listaCompras = novaLista
        mapaCapas = novoMapa
        notifyDataSetChanged()
    }
}