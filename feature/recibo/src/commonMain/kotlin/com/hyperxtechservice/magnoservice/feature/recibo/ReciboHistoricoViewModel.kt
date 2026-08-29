package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.common.DocType
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import com.hyperxtechservice.magnoservice.core.data.repository.DocumentoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReciboHistoricoViewModel(
    private val documentoRepository: DocumentoRepository,
    clienteRepository: ClienteRepository
) : ViewModel() {

    private val _filtroClienteId = MutableStateFlow<String?>(null)
    val filtroClienteId: StateFlow<String?> = _filtroClienteId

    val clientes: StateFlow<List<Cliente>> = clienteRepository.observarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recibos: StateFlow<List<Documento>> = combine(
        documentoRepository.observarPorTipo(DocType.RECIBO),
        _filtroClienteId
    ) { lista, filtro ->
        if (filtro == null) lista else lista.filter { it.clienteId == filtro }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun filtrarPorCliente(clienteId: String?) {
        _filtroClienteId.value = clienteId
    }

    fun excluirRecibo(documentoId: String) {
        viewModelScope.launch {
            documentoRepository.excluirRecibo(documentoId)
        }
    }
}
