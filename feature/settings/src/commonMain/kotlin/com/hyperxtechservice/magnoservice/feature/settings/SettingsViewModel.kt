package com.hyperxtechservice.magnoservice.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.data.model.EmpresaPerfil
import com.hyperxtechservice.magnoservice.core.data.repository.EmpresaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val empresaRepository: EmpresaRepository) : ViewModel() {

    private val _estado = MutableStateFlow(EmpresaPerfil.VAZIO)
    val estado: StateFlow<EmpresaPerfil> = _estado.asStateFlow()

    private val _salvando = MutableStateFlow(false)
    val salvando: StateFlow<Boolean> = _salvando.asStateFlow()

    init {
        viewModelScope.launch {
            empresaRepository.observar().collect { perfil -> _estado.value = perfil }
        }
    }

    fun atualizarNome(nome: String) {
        _estado.value = _estado.value.copy(nome = nome)
    }

    fun atualizarDocumento(documento: String) {
        _estado.value = _estado.value.copy(documento = documento)
    }

    fun atualizarEndereco(endereco: String) {
        _estado.value = _estado.value.copy(endereco = endereco)
    }

    fun atualizarTelefone(telefone: String) {
        _estado.value = _estado.value.copy(telefone = telefone)
    }

    fun atualizarLogo(bytes: ByteArray) {
        _estado.value = _estado.value.copy(logoBytes = bytes)
    }

    fun atualizarInscricaoEstadual(inscricaoEstadual: String) {
        _estado.value = _estado.value.copy(inscricaoEstadual = inscricaoEstadual)
    }

    fun atualizarInscricaoMunicipal(inscricaoMunicipal: String) {
        _estado.value = _estado.value.copy(inscricaoMunicipal = inscricaoMunicipal)
    }

    fun atualizarEmail(email: String) {
        _estado.value = _estado.value.copy(email = email)
    }

    fun atualizarResponsavelNome(nome: String) {
        _estado.value = _estado.value.copy(responsavelNome = nome)
    }

    fun atualizarResponsavelCargo(cargo: String) {
        _estado.value = _estado.value.copy(responsavelCargo = cargo)
    }

    fun atualizarAssinatura(bytes: ByteArray?) {
        _estado.value = _estado.value.copy(assinaturaBytes = bytes)
    }

    fun salvar() {
        viewModelScope.launch {
            _salvando.value = true
            empresaRepository.salvar(_estado.value)
            _salvando.value = false
        }
    }
}
