package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.loja_de_jogos_digitais.JogoActivity
import com.example.loja_de_jogos_digitais.R
import com.example.loja_de_jogos_digitais.database.LocalCompra

/**
 * Adaptador para a listagem do histórico de compras do usuário.
 * Exibe detalhes da transação, como título do jogo, preço, data e método de pagamento.
 */
class HistoricoComprasAdapter(
    private var listaCompras: List<LocalCompra>,
    private var mapaCapas: Map<Int, String>
) : RecyclerView.Adapter<HistoricoComprasAdapter.CompraViewHolder>() {

    /**
     * ViewHolder que referencia os elementos visuais de cada registro de compra.
     */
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

        // Lógica para exibição do preço (Grátis vs Valor monetário)
        if (compra.valorTotal == 0.0 || compra.pagamento == "GRATIS") {
            holder.tvPreco.text = "Grátis"
        } else {
            holder.tvPreco.text = String.format("R$ %.2f", compra.valorTotal).replace(".", ",")
        }

        holder.tvDataCompra.text = compra.dataCompra
        holder.tvNumCopias.text = compra.quantia.toString().padStart(2, '0')
        holder.tvPagamento.text = compra.pagamento

        // Busca a URL da capa no mapa de recursos sincronizados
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

        // Configura ações de navegação para a tela de detalhes do jogo a partir do histórico
        val clickListener = View.OnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            intent.putExtra("JOGO_ID", compra.jogoFk)
            context.startActivity(intent)
        }

        holder.imgCapa.setOnClickListener(clickListener)
        holder.tvTitulo.setOnClickListener(clickListener)
    }

    override fun getItemCount(): Int = listaCompras.size

    /**
     * Atualiza os dados do adaptador e notifica a mudança para a interface.
     */
    fun atualizarLista(novaLista: List<LocalCompra>, novoMapa: Map<Int, String>) {
        listaCompras = novaLista
        mapaCapas = novoMapa
        notifyDataSetChanged()
    }
}
