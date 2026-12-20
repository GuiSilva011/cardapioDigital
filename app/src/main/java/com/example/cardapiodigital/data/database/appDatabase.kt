package com.example.cardapiodigital.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.cardapiodigital.data.dao.BebidaDao
import com.example.cardapiodigital.data.dao.CardapioBebidaDao
import com.example.cardapiodigital.data.dao.CardapioDao
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CardapioBebidaExclusaoEntity
import com.example.cardapiodigital.data.entity.CardapioCategoriaEntity
import com.example.cardapiodigital.data.entity.CardapioEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import org.json.JSONArray

@Database(
    entities = [
        BebidaEntity::class,
        CardapioEntity::class,
        CardapioCategoriaEntity::class,
        CardapioBebidaExclusaoEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bebidaDao(): BebidaDao

    abstract fun cardapioDao(): CardapioDao

    abstract fun cardapioBebidaDao(): CardapioBebidaDao

    companion object {

        private const val ARQUIVO_BEBIDAS_INICIAIS = "bebidas_iniciais.json"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE bebidas ADD COLUMN categoria TEXT NOT NULL DEFAULT 'DRINKS_ESPECIAIS'"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cardapio_categorias (
                        cardapioId INTEGER NOT NULL,
                        categoria TEXT NOT NULL,
                        ordem INTEGER NOT NULL,
                        PRIMARY KEY(cardapioId, categoria),
                        FOREIGN KEY(cardapioId) REFERENCES cardapios(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_cardapio_categorias_cardapioId ON cardapio_categorias(cardapioId)"
                )

                db.execSQL(
                    """
                    INSERT INTO cardapio_categorias(cardapioId, categoria, ordem)
                    SELECT DISTINCT cardapioId, 'DRINKS_ESPECIAIS', 0
                    FROM cardapio_bebidas
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS cardapio_bebida_exclusoes (
                        cardapioId INTEGER NOT NULL,
                        bebidaId INTEGER NOT NULL,
                        PRIMARY KEY(cardapioId, bebidaId),
                        FOREIGN KEY(cardapioId) REFERENCES cardapios(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(bebidaId) REFERENCES bebidas(id)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_cardapio_bebida_exclusoes_cardapioId ON cardapio_bebida_exclusoes(cardapioId)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_cardapio_bebida_exclusoes_bebidaId ON cardapio_bebida_exclusoes(bebidaId)"
                )

                db.execSQL(
                    """
                    INSERT INTO cardapio_bebida_exclusoes(cardapioId, bebidaId)
                    SELECT cc.cardapioId, b.id
                    FROM cardapio_categorias cc
                    CROSS JOIN bebidas b
                    WHERE cc.categoria = 'DRINKS_ESPECIAIS'
                      AND NOT EXISTS (
                          SELECT 1
                          FROM cardapio_bebidas cb
                          WHERE cb.cardapioId = cc.cardapioId
                            AND cb.bebidaId = b.id
                      )
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE cardapio_bebidas")
            }
        }

        private fun migracao2Para3(context: Context) = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val catalogoVazio = db.query("SELECT 1 FROM bebidas LIMIT 1").use {
                    !it.moveToFirst()
                }
                if (catalogoVazio) cadastrarBebidasIniciais(context, db)
            }
        }

        private fun cadastroInicialBebidas(context: Context) = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                cadastrarBebidasIniciais(context, db)
            }
        }

        private fun cadastrarBebidasIniciais(context: Context, db: SupportSQLiteDatabase) {
            val conteudo = try {
                context.assets.open(ARQUIVO_BEBIDAS_INICIAIS)
                    .bufferedReader().use { it.readText() }
            } catch (e: java.io.IOException) {
                android.util.Log.w("AppDatabase", "Asset $ARQUIVO_BEBIDAS_INICIAIS não encontrado", e)
                return
            }
            val bebidas = try {
                JSONArray(conteudo)
            } catch (e: org.json.JSONException) {
                android.util.Log.e("AppDatabase", "JSON inválido em $ARQUIVO_BEBIDAS_INICIAIS", e)
                return
            }
            val cadastradas = mutableSetOf<Pair<String, String>>()
            val criadoEm = System.currentTimeMillis()

            for (indice in 0 until bebidas.length()) {
                val bebida = bebidas.getJSONObject(indice)
                val nome = bebida.getString("nome").trim()
                val descricao = bebida.optString("descricao").trim()
                val categoria = CategoriaBebida.fromKey(
                    bebida.optString("categoria").trim()
                ).name

                if (nome.isBlank() || !cadastradas.add(categoria to nome.lowercase())) continue

                db.execSQL(
                    """
                    INSERT INTO bebidas (nome, descricao, categoria, imagemPath, ativo, criadoEm)
                    VALUES (?, ?, ?, NULL, 1, ?)
                    """.trimIndent(),
                    arrayOf<Any>(nome, descricao, categoria, criadoEm)
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cardapio_database"
                )
                    .addMigrations(MIGRATION_1_2, migracao2Para3(context.applicationContext))
                    .addCallback(cadastroInicialBebidas(context.applicationContext))
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
