package com.example.cardapiodigital.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cardapiodigital.data.database.AppDatabase
import com.example.cardapiodigital.data.entity.BebidaEntity
import com.example.cardapiodigital.data.entity.CategoriaBebida
import com.example.cardapiodigital.data.entity.CardapioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CardapioViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val cardapioDao = database.cardapioDao()
    private val bebidaDao = database.bebidaDao()
    private val cardapioBebidaDao = database.cardapioBebidaDao()

    private val _bebidasCardapioAtivo =
        MutableStateFlow<List<BebidaEntity>>(emptyList())
    val bebidasCardapioAtivo = _bebidasCardapioAtivo.asStateFlow()

    val cardapios = cardapioDao
        .listarTodos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val cardapioAtivo = cardapioDao
        .observarCardapioAtivo()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    val bebidasDisponiveis = bebidaDao
        .listarTodas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _categoriasSelecionadas =
        MutableStateFlow<Set<String>>(emptySet())
    val categoriasSelecionadas = _categoriasSelecionadas.asStateFlow()

    private val _bebidasExcluidas =
        MutableStateFlow<Set<Long>>(emptySet())
    val bebidasExcluidas = _bebidasExcluidas.asStateFlow()

    init {
        garantirCardapioFixo()
        observarBebidasCardapioAtivo()
    }

    private fun garantirCardapioFixo() {
        viewModelScope.launch {
            if (cardapioDao.buscarCardapioFixo() == null) {
                cardapioDao.inserir(
                    CardapioEntity(
                        nome = "Cardápio Fixo",
                        descricao = "Cardápio principal",
                        fixo = true,
                        ativo = true
                    )
                )
            }
        }
    }

    fun criarCardapio(nome: String, descricao: String) {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isBlank()) return

        viewModelScope.launch {
            cardapioDao.inserir(
                CardapioEntity(
                    nome = nomeLimpo,
                    descricao = descricao.trim(),
                    fixo = false,
                    ativo = false
                )
            )
        }
    }

    fun editarCardapio(
        cardapio: CardapioEntity,
        nome: String,
        descricao: String
    ) {
        val nomeLimpo = nome.trim()
        if (nomeLimpo.isBlank()) return

        viewModelScope.launch {
            cardapioDao.atualizar(
                cardapio.copy(
                    nome = nomeLimpo,
                    descricao = descricao.trim()
                )
            )
        }
    }

    fun ativarCardapio(cardapioId: Long) {
        viewModelScope.launch {
            cardapioDao.ativarCardapio(cardapioId)
        }
    }

    fun excluirCardapio(cardapio: CardapioEntity) {
        if (cardapio.fixo) return

        viewModelScope.launch {
            val estavaAtivo = cardapio.ativo
            cardapioDao.excluirPersonalizado(cardapio.id)

            if (estavaAtivo) {
                cardapioDao.buscarCardapioFixo()?.let {
                    cardapioDao.ativarCardapio(it.id)
                }
            }
        }
    }

    fun carregarConfiguracaoCardapio(cardapioId: Long) {
        _categoriasSelecionadas.value = emptySet()
        _bebidasExcluidas.value = emptySet()

        viewModelScope.launch {
            _categoriasSelecionadas.value =
                cardapioBebidaDao.listarCategorias(cardapioId).toSet()
            _bebidasExcluidas.value =
                cardapioBebidaDao.listarIdsBebidasExcluidas(cardapioId).toSet()
        }
    }

    fun alterarSelecaoCategoria(
        categoria: String,
        selecionada: Boolean
    ) {
        _categoriasSelecionadas.value =
            _categoriasSelecionadas.value.toMutableSet().apply {
                if (selecionada) add(categoria) else remove(categoria)
            }
    }

    fun alterarDisponibilidadeBebida(
        bebidaId: Long,
        habilitada: Boolean
    ) {
        _bebidasExcluidas.value =
            _bebidasExcluidas.value.toMutableSet().apply {
                if (habilitada) remove(bebidaId) else add(bebidaId)
            }
    }

    fun salvarConfiguracaoCardapio(
        cardapioId: Long,
        aoConcluir: () -> Unit
    ) {
        viewModelScope.launch {
            val categoriasOrdenadas = CategoriaBebida.entries
                .map { it.name }
                .filter { it in _categoriasSelecionadas.value }

            val categoriasAtivas = categoriasOrdenadas.toSet()
            val exclusoesValidas = bebidasDisponiveis.value
                .filter {
                    it.categoria in categoriasAtivas &&
                        it.id in _bebidasExcluidas.value
                }
                .map { it.id }

            cardapioBebidaDao.substituirConfiguracaoCardapio(
                cardapioId = cardapioId,
                categorias = categoriasOrdenadas,
                bebidaIdsExcluidas = exclusoesValidas
            )
            aoConcluir()
        }
    }

    fun limparConfiguracaoCardapio() {
        _categoriasSelecionadas.value = emptySet()
        _bebidasExcluidas.value = emptySet()
    }

    private fun observarBebidasCardapioAtivo() {
        viewModelScope.launch {
            cardapioDao.observarCardapioAtivo().collectLatest { cardapio ->
                if (cardapio == null) {
                    _bebidasCardapioAtivo.value = emptyList()
                } else {
                    cardapioBebidaDao
                        .listarBebidasDoCardapio(cardapio.id)
                        .collect { bebidas ->
                            _bebidasCardapioAtivo.value = bebidas
                        }
                }
            }
        }
    }
}
