package com.example.cardapiodigital.data.entity

/*
 * A descrição da bebida guarda um ingrediente por linha.
 * Marcadores digitados pelo usuário ("-", "•", "*") são ignorados.
 */
fun BebidaEntity.ingredientes(): List<String> =
    descricao.lines()
        .map { linha -> linha.trim().trimStart('-', '•', '*').trim() }
        .filter { it.isNotEmpty() }

/*
 * Resumo em uma linha, para cards pequenos: "Gin, Campari, Vermute tinto".
 */
fun BebidaEntity.resumoIngredientes(): String =
    ingredientes().joinToString(", ")
