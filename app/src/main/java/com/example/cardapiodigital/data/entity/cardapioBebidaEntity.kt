package com.example.cardapiodigital.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "cardapio_categorias",
    primaryKeys = ["cardapioId", "categoria"],
    foreignKeys = [
        ForeignKey(
            entity = CardapioEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardapioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("cardapioId")]
)
data class CardapioCategoriaEntity(
    val cardapioId: Long,
    val categoria: String,
    val ordem: Int = 0
)

@Entity(
    tableName = "cardapio_bebida_exclusoes",
    primaryKeys = ["cardapioId", "bebidaId"],
    foreignKeys = [
        ForeignKey(
            entity = CardapioEntity::class,
            parentColumns = ["id"],
            childColumns = ["cardapioId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = BebidaEntity::class,
            parentColumns = ["id"],
            childColumns = ["bebidaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("cardapioId"),
        Index("bebidaId")
    ]
)
data class CardapioBebidaExclusaoEntity(
    val cardapioId: Long,
    val bebidaId: Long
)
