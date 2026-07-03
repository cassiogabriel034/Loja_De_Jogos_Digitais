package com.example.loja_de_jogos_digitais.adapter

import android.content.Intent
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.JogoActivity
import com.example.loja_de_jogos_digitais.model.JogoBibliotecaUI
import com.example.loja_de_jogos_digitais.R

/**
 * Adaptador responsável por exibir os jogos na biblioteca do usuário.
 * Gerencia a exibição da capa, título, data da última sessão e quantidade de cópias.
 */
class BibliotecaAdapter(
    private val listaJogos: List<JogoBibliotecaUI>,
    private val onPlayClick: (JogoBibliotecaUI) -> Unit
) : RecyclerView.Adapter<BibliotecaAdapter.BibliotecaViewHolder>() {

    /**
     * ViewHolder que mantém as referências dos componentes visuais de cada item da biblioteca.
     */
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

        Glide.with(holder.itemView.context)
            .load(jogo.capaUrl)
            .placeholder(android.R.color.darker_gray)
            .error(android.R.color.darker_gray)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(holder.imgCapaJogo)

        // Ação de "Jogar" (apenas atualiza a data no banco/UI)
        holder.btnPlayJogo.setOnClickListener {
            onPlayClick(jogo)
        }

        // Navegação para a tela de detalhes do jogo ao clicar na capa ou no título
        val clickNavegacao = View.OnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, JogoActivity::class.java)
            // Pegamos o ID do jogo da primeira cópia vinculada
            val jogoId = jogo.copiasVinculadas.firstOrNull()?.jogoFk ?: -1
            if (jogoId != -1) {
                intent.putExtra("JOGO_ID", jogoId)
                context.startActivity(intent)
            }
        }

        holder.imgCapaJogo.setOnClickListener(clickNavegacao)
        holder.tvTituloJogo.setOnClickListener(clickNavegacao)
    }

    override fun getItemCount(): Int = listaJogos.size
}
