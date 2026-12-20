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
    version = 5,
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

        /*
         * Cadastra as bebidas iniciais somente se o catálogo estiver vazio,
         * para nunca duplicar nem sobrescrever bebidas do usuário.
         *
         * 3 → 4: bancos criados na versão 3 antes de o arquivo
         * bebidas_iniciais.json existir ficaram sem o catálogo inicial.
         */
        private fun migracaoCadastroInicial(
            context: Context,
            de: Int,
            para: Int
        ) = object : Migration(de, para) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val catalogoVazio = db.query("SELECT 1 FROM bebidas LIMIT 1").use {
                    !it.moveToFirst()
                }
                if (catalogoVazio) cadastrarBebidasIniciais(context, db)
            }
        }

        /*
         * 4 → 5: as descrições passaram a ter um ingrediente por linha.
         * Atualiza apenas as bebidas do catálogo inicial (mesmo nome e categoria)
         * cuja descrição ainda está no formato antigo, em uma linha só.
         */
        private fun migracaoIngredientesEmLinhas(context: Context) = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                lerBebidasIniciais(context).forEach { bebida ->
                    db.execSQL(
                        """
                        UPDATE bebidas SET descricao = ?
                        WHERE nome = ? AND categoria = ? AND instr(descricao, char(10)) = 0
                        """.trimIndent(),
                        arrayOf<Any>(bebida.descricao, bebida.nome, bebida.categoria)
                    )
                }
            }
        }

        private fun cadastroInicialBebidas(context: Context) = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                cadastrarBebidasIniciais(context, db)
            }
        }

        private class BebidaInicial(
            val nome: String,
            val descricao: String,
            val categoria: String
        )

        /*
         * Lê o catálogo inicial de assets/bebidas_iniciais.json.
         * Retorna lista vazia se o arquivo não existir ou for inválido.
         */
        private fun lerBebidasIniciais(context: Context): List<BebidaInicial> {
            val conteudo = try {
                context.assets.open(ARQUIVO_BEBIDAS_INICIAIS)
                    .bufferedReader().use { it.readText() }
            } catch (e: java.io.IOException) {
                android.util.Log.w("AppDatabase", "Asset $ARQUIVO_BEBIDAS_INICIAIS não encontrado", e)
                return emptyList()
            }
            val bebidas = try {
                JSONArray(conteudo)
            } catch (e: org.json.JSONException) {
                android.util.Log.e("AppDatabase", "JSON inválido em $ARQUIVO_BEBIDAS_INICIAIS", e)
                return emptyList()
            }
            val vistas = mutableSetOf<Pair<String, String>>()

            return (0 until bebidas.length()).mapNotNull { indice ->
                val bebida = bebidas.getJSONObject(indice)
                val nome = bebida.getString("nome").trim()
                val categoria = CategoriaBebida.fromKey(
                    bebida.optString("categoria").trim()
                ).name

                if (nome.isBlank() || !vistas.add(categoria to nome.lowercase())) {
                    null
                } else {
                    BebidaInicial(
                        nome = nome,
                        descricao = bebida.optString("descricao").trim(),
                        categoria = categoria
                    )
                }
            }
        }

        private fun cadastrarBebidasIniciais(context: Context, db: SupportSQLiteDatabase) {
            val criadoEm = System.currentTimeMillis()

            lerBebidasIniciais(context).forEach { bebida ->
                db.execSQL(
                    """
                    INSERT INTO bebidas (nome, descricao, categoria, imagemPath, ativo, criadoEm)
                    VALUES (?, ?, ?, NULL, 1, ?)
                    """.trimIndent(),
                    arrayOf<Any>(bebida.nome, bebida.descricao, bebida.categoria, criadoEm)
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
                    .addMigrations(
                        MIGRATION_1_2,
                        migracaoCadastroInicial(context.applicationContext, 2, 3),
                        migracaoCadastroInicial(context.applicationContext, 3, 4),
                        migracaoIngredientesEmLinhas(context.applicationContext)
                    )
                    .addCallback(cadastroInicialBebidas(context.applicationContext))
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
