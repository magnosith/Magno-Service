package com.hyperxtechservice.magnoservice.feature.cliente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ClienteListViewModel(private val clienteRepository: ClienteRepository) : ViewModel() {

    private val _busca = MutableStateFlow("")
    val busca: StateFlow<String> = _busca

    val clientes: StateFlow<List<Cliente>> = combine(clienteRepository.observarTodos(), _busca) { lista, filtro ->
        if (filtro.isBlank()) lista else lista.filter { it.nome.contains(filtro, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun buscar(texto: String) {
        _busca.value = texto
    }
}
