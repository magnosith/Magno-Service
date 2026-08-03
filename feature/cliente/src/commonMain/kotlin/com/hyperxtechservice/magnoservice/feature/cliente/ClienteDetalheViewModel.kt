package com.hyperxtechservice.magnoservice.feature.cliente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import com.hyperxtechservice.magnoservice.core.data.repository.DocumentoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Tela de visão geral: todos os documentos (por enquanto, recibos) já emitidos para um cliente. */
class ClienteDetalheViewModel(
    private val clienteId: String,
    private val clienteRepository: ClienteRepository,
    private val documentoRepository: DocumentoRepository
) : ViewModel() {

    private val _cliente = MutableStateFlow<Cliente?>(null)
    val cliente: StateFlow<Cliente?> = _cliente

    val documentos: StateFlow<List<Documento>> = documentoRepository.observarPorCliente(clienteId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            _cliente.value = clienteRepository.buscarPorId(clienteId)
        }
    }
}
