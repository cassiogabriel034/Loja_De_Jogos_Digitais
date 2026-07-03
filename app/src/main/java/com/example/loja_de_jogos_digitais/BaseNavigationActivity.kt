package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity

/**
 * Activity base que centraliza a lógica de navegação do menu inferior.
 * Todas as Activities que possuem o menu de navegação comum devem herdar desta classe.
 */
abstract class BaseNavigationActivity : AppCompatActivity() {

    /**
     * Configura os listeners de clique para os ícones do menu inferior.
     * Deve ser chamado no onCreate das classes filhas.
     */
    protected fun configurarMenuInferior() {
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

    /**
     * Executa a transição entre Activities, garantindo que a tela destino
     * não seja a mesma que a atual e gerenciando a pilha de atividades.
     */
    private fun navegarPara(destino: Class<*>) {
        if (this::class.java != destino) {
            val intent = Intent(this, destino)
            
            // Traz a instância existente para frente se ela já estiver na pilha,
            // otimizando o uso de memória e a experiência do usuário.
            intent.flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            
            startActivity(intent)
        }
    }
}
