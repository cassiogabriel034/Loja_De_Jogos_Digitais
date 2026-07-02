package com.example.loja_de_jogos_digitais.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LocalBiblioteca::class, LocalCompra::class, LocalAvaliacao::class, LocalPerfil::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun jogoDao(): JogoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // O nome físico do arquivo do banco de dados no celular será "loja_jogos_database"
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "loja_jogos_database"
                ).allowMainThreadQueries() // Nota: Em produção o ideal é rodar em Background Coroutines, mas isso facilita seus testes iniciais
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}