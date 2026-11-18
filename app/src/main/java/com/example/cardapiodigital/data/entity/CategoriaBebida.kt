package com.example.cardapiodigital.data.entity

enum class CategoriaBebida(
    val titulo: String
) {
    CAIPIRINHAS_CLASSICAS("Caipirinhas clássicas"),
    DRINKS_SEM_ALCOOL("Drinks sem álcool"),
    GINS("Gins"),
    DRINKS_ESPECIAIS("Drinks especiais"),
    COQUETELARIA_CLASSICA("Coquetelaria clássica");

    companion object {
        val padrao: CategoriaBebida = DRINKS_ESPECIAIS

        fun fromKey(key: String): CategoriaBebida =
            entries.firstOrNull { it.name == key } ?: padrao
    }
}
