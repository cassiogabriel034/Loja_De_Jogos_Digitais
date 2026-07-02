package com.example.loja_de_jogos_digitais

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loja_de_jogos_digitais.database.AppDatabase

class HistoricoAvaliacoesActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico_avaliacoes)

        db = AppDatabase.getDatabase(this)
        recycler = findViewById(R.id.recyclerMinhasAvaliacoes)
        recycler.layoutManager = LinearLayoutManager(this)

        carregarAvaliacoes()
        configurarMenuInferior()
    }

    private fun carregarAvaliacoes() {
        val avaliacoes = db.jogoDao().obterMinhasAvaliacoes()

        if (avaliacoes.isEmpty()) {
            Toast.makeText(this, "Nenhuma avaliação encontrada.", Toast.LENGTH_SHORT).show()
        }

        // 🌟 Usando o novo Adapter exclusivo do histórico!
        val adapter = HistoricoAvaliacoesAdapter(avaliacoes)
        recycler.adapter = adapter
    }

    private fun configurarMenuInferior() {
        val bottomNav = findViewById<LinearLayout>(R.id.bottomNavigation)

        bottomNav.findViewById<android.view.View>(R.id.icone_biblioteca)?.setOnClickListener {
            startActivity(Intent(this, BibliotecaActivity::class.java))
            finish()
        }

        bottomNav.findViewById<android.view.View>(R.id.icone_usuario)?.setOnClickListener {
            // startActivity(Intent(this, PerfilActivity::class.java))
            // finish()
        }

        bottomNav.findViewById<android.view.View>(R.id.icone_avaliacoes)?.setOnClickListener {
            // Nada a fazer, já estamos na tela
        }
    }
}