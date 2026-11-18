package com.example.cardapiodigital.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CardapioBebidaExclusaoEntity
import com.example.cardapiodigital.data.entity.CardapioCategoriaEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class CardapioBebidaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun adicionarCategorias(
        categorias: List<CardapioCategoriaEntity>
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun adicionarExclusoes(
        exclusoes: List<CardapioBebidaExclusaoEntity>
    )

    @Query("DELETE FROM cardapio_categorias WHERE cardapioId = :cardapioId")
    protected abstract suspend fun removerCategorias(cardapioId: Long)

    @Query("DELETE FROM cardapio_bebida_exclusoes WHERE cardapioId = :cardapioId")
    protected abstract suspend fun removerExclusoes(cardapioId: Long)

    @Query(
        """
        SELECT categoria
        FROM cardapio_categorias
        WHERE cardapioId = :cardapioId
        ORDER BY ordem ASC
        """
    )
    abstract suspend fun listarCategorias(cardapioId: Long): List<String>

    @Query(
        """
        SELECT bebidaId
        FROM cardapio_bebida_exclusoes
        WHERE cardapioId = :cardapioId
        """
    )
    abstract suspend fun listarIdsBebidasExcluidas(cardapioId: Long): List<Long>

    @Query(
        """
        SELECT bebidas.*
        FROM bebidas
        INNER JOIN cardapio_categorias
            ON bebidas.categoria = cardapio_categorias.categoria
            AND cardapio_categorias.cardapioId = :cardapioId
        LEFT JOIN cardapio_bebida_exclusoes
            ON bebidas.id = cardapio_bebida_exclusoes.bebidaId
            AND cardapio_bebida_exclusoes.cardapioId = :cardapioId
        WHERE bebidas.ativo = 1
            AND cardapio_bebida_exclusoes.bebidaId IS NULL
        ORDER BY cardapio_categorias.ordem ASC, bebidas.nome ASC
        """
    )
    abstract fun listarBebidasDoCardapio(
        cardapioId: Long
    ): Flow<List<BebidaEntity>>

    @Transaction
    open suspend fun substituirConfiguracaoCardapio(
        cardapioId: Long,
        categorias: List<String>,
        bebidaIdsExcluidas: List<Long>
    ) {
        removerExclusoes(cardapioId)
        removerCategorias(cardapioId)

        if (categorias.isNotEmpty()) {
            adicionarCategorias(
                categorias.mapIndexed { index, categoria ->
                    CardapioCategoriaEntity(
                        cardapioId = cardapioId,
                        categoria = categoria,
                        ordem = index
                    )
                }
            )
        }

        if (bebidaIdsExcluidas.isNotEmpty()) {
            adicionarExclusoes(
                bebidaIdsExcluidas.map { bebidaId ->
                    CardapioBebidaExclusaoEntity(
                        cardapioId = cardapioId,
                        bebidaId = bebidaId
                    )
                }
            )
        }
    }
}
