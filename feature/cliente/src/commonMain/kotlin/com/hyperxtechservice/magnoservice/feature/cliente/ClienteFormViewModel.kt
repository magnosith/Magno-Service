package com.hyperxtechservice.magnoservice.feature.cliente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClienteFormState(
    val id: String? = null,
    val nome: String = "",
    val documento: String = "",
    val telefone: String = "",
    val email: String = "",
    val endereco: String = ""
) {
    val valido: Boolean get() = nome.isNotBlank()
}

class ClienteFormViewModel(private val clienteRepository: ClienteRepository) : ViewModel() {

    private val _estado = MutableStateFlow(ClienteFormState())
    val estado: StateFlow<ClienteFormState> = _estado.asStateFlow()

    private val _salvo = MutableStateFlow(false)
    val salvo: StateFlow<Boolean> = _salvo.asStateFlow()

    fun carregar(clienteId: String) {
        viewModelScope.launch {
            clienteRepository.buscarPorId(clienteId)?.let { cliente ->
                _estado.value = ClienteFormState(
                    id = cliente.id,
                    nome = cliente.nome,
                    documento = cliente.documento,
                    telefone = cliente.telefone,
                    email = cliente.email,
                    endereco = cliente.endereco
                )
            }
        }
    }

    fun atualizar(transform: (ClienteFormState) -> ClienteFormState) {
        _estado.value = transform(_estado.value)
    }

    fun salvar() {
        val estadoAtual = _estado.value
        if (!estadoAtual.valido) return
        viewModelScope.launch {
            clienteRepository.salvar(
                nome = estadoAtual.nome,
                documento = estadoAtual.documento,
                telefone = estadoAtual.telefone,
                email = estadoAtual.email,
                endereco = estadoAtual.endereco,
                id = estadoAtual.id
            )
            _salvo.value = true
        }
    }
}
