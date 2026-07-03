package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

// Tornamos a classe "open" (ou abstract) para que outras possam herdar dela
abstract class BaseNavigationActivity : AppCompatActivity() {

    // Método que será chamado pelas Activities filhas
    protected fun configurarMenuInferior() {
        // Encontra os botões e configura os cliques de forma segura (usando o ?.)
        findViewById<ImageView>(R.id.icone_biblioteca)?.setOnClickListener {
            navegarPara(BibliotecaActivity::class.java)
        }

        findViewById<ImageView>(R.id.icone_compras)?.setOnClickListener {
            navegarPara(HistoricoComprasActivity::class.java)
        }

        findViewById<ImageView>(R.id.icone_home)?.setOnClickListener {
            navegarPara(MainHomeActivity::class.java)
        }

        findViewById<ImageView>(R.id.icone_usuario)?.setOnClickListener {
            navegarPara(ContaActivity::class.java)
        }

        findViewById<ImageView>(R.id.icone_avaliacoes)?.setOnClickListener {
            navegarPara(HistoricoAvaliacoesActivity::class.java)
        }
    }

    private fun navegarPara(destino: Class<*>) {
        // Verifica se o destino NÃO É a tela atual (evita recarregar a tela em que já estamos)
        if (this::class.java != destino) {
            val intent = Intent(this, destino)

            // FLAG_ACTIVITY_REORDER_TO_FRONT: Dica de ouro!
            // Se a tela já estiver aberta na pilha, ele apenas traz ela para frente
            // em vez de criar 50 instâncias da mesma tela e travar o app.
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT

            startActivity(intent)
        }
    }
}