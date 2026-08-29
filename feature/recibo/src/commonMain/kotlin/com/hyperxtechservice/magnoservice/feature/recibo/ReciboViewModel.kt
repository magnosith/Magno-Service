package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.ParcelasCartao
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.EmpresaPerfil
import com.hyperxtechservice.magnoservice.core.data.model.Recibo
import com.hyperxtechservice.magnoservice.core.data.model.ReciboItem
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import com.hyperxtechservice.magnoservice.core.data.repository.DocumentoRepository
import com.hyperxtechservice.magnoservice.core.data.repository.EmpresaRepository
import com.hyperxtechservice.magnoservice.core.export.MimeTypes
import com.hyperxtechservice.magnoservice.core.export.ShareController
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFileSaver
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReciboModo { FORMULARIO, PREVIEW, SALVO }

data class ItemFormState(
    val descricao: String = "",
    val valorTexto: String = ""
) {
    val valor: Double get() = valorTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
}

data class ReciboFormState(
    val clienteId: String? = null,
    val itens: List<ItemFormState> = listOf(ItemFormState()),
    val observacao: String = "",
    val formaPagamento: FormaPagamento = FormaPagamento.PIX,
    val parcelas: ParcelasCartao = ParcelasCartao.A_VISTA,
    val erro: String? = null
) {
    val valorTotal: Double get() = itens.sumOf { it.valor }
    val valido: Boolean get() = clienteId != null &&
        itens.isNotEmpty() &&
        itens.all { it.descricao.isNotBlank() && it.valor > 0.0 }
}

class ReciboViewModel(
    private val clienteRepository: ClienteRepository,
    private val empresaRepository: EmpresaRepository,
    private val documentoRepository: DocumentoRepository,
    private val shareController: ShareController
) : ViewModel() {

    val clientes: StateFlow<List<Cliente>> = clienteRepository.observarTodos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val empresa: StateFlow<EmpresaPerfil> = empresaRepository.observar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), EmpresaPerfil.VAZIO)

    private val _form = MutableStateFlow(ReciboFormState())
    val form: StateFlow<ReciboFormState> = _form.asStateFlow()

    private val _modo = MutableStateFlow(ReciboModo.FORMULARIO)
    val modo: StateFlow<ReciboModo> = _modo.asStateFlow()

    private val _reciboSalvo = MutableStateFlow<Recibo?>(null)
    val reciboSalvo: StateFlow<Recibo?> = _reciboSalvo.asStateFlow()

    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    fun atualizarForm(transform: (ReciboFormState) -> ReciboFormState) {
        _form.value = transform(_form.value).copy(erro = null)
    }

    fun clienteSelecionado(): Cliente? = clientes.value.firstOrNull { it.id == _form.value.clienteId }

    fun criarCliente(nome: String, documento: String, telefone: String, email: String, endereco: String) {
        if (nome.isBlank()) return
        viewModelScope.launch {
            val cliente = clienteRepository.salvar(
                nome = nome,
                documento = documento,
                telefone = telefone,
                email = email,
                endereco = endereco
            )
            atualizarForm { it.copy(clienteId = cliente.id) }
        }
    }

    fun adicionarItem() {
        atualizarForm { it.copy(itens = it.itens + ItemFormState()) }
    }

    fun removerItem(indice: Int) {
        atualizarForm { it.copy(itens = it.itens.filterIndexed { i, _ -> i != indice }) }
    }

    fun atualizarItem(indice: Int, transform: (ItemFormState) -> ItemFormState) {
        atualizarForm { it.copy(itens = it.itens.mapIndexed { i, item -> if (i == indice) transform(item) else item }) }
    }

    fun irParaPreview() {
        val estado = _form.value
        if (!estado.valido) {
            _form.value = estado.copy(erro = "Selecione o cliente e informe descrição e valor de cada item")
            return
        }
        _modo.value = ReciboModo.PREVIEW
    }

    fun voltarParaFormulario() {
        _modo.value = ReciboModo.FORMULARIO
    }

    fun salvar() {
        val estado = _form.value
        val clienteId = estado.clienteId ?: return
        val itens = estado.itens.map { ReciboItem(descricao = it.descricao, valor = it.valor) }
        val documentoExistenteId = _reciboSalvo.value?.documento?.id
        viewModelScope.launch {
            runCatching {
                if (documentoExistenteId != null) {
                    documentoRepository.atualizarRecibo(
                        documentoId = documentoExistenteId,
                        clienteId = clienteId,
                        itens = itens,
                        formaPagamento = estado.formaPagamento,
                        parcelas = estado.parcelas,
                        observacao = estado.observacao
                    )
                } else {
                    documentoRepository.salvarRecibo(
                        clienteId = clienteId,
                        itens = itens,
                        formaPagamento = estado.formaPagamento,
                        parcelas = estado.parcelas,
                        observacao = estado.observacao
                    )
                }
            }.onSuccess { recibo ->
                _reciboSalvo.value = recibo
                _modo.value = ReciboModo.SALVO
            }.onFailure { erro ->
                erro.printStackTrace()
                _form.value = estado.copy(erro = "Não foi possível salvar o recibo: ${erro.message}")
            }
        }
    }

    fun carregarRecibo(documentoId: String) {
        viewModelScope.launch {
            val recibo = documentoRepository.buscarRecibo(documentoId) ?: return@launch
            _form.value = ReciboFormState(
                clienteId = recibo.documento.clienteId,
                itens = recibo.detalhe.itens.map {
                    ItemFormState(descricao = it.descricao, valorTexto = it.valor.toString())
                },
                observacao = recibo.detalhe.observacao,
                formaPagamento = recibo.detalhe.formaPagamento,
                parcelas = recibo.detalhe.parcelas
            )
            _reciboSalvo.value = recibo
            _modo.value = ReciboModo.SALVO
        }
    }

    fun excluirRecibo(aoConcluir: () -> Unit) {
        val documentoId = _reciboSalvo.value?.documento?.id ?: return
        viewModelScope.launch {
            runCatching {
                documentoRepository.excluirRecibo(documentoId)
            }.onSuccess {
                aoConcluir()
            }.onFailure { erro ->
                erro.printStackTrace()
                _mensagem.value = "Não foi possível excluir o recibo"
            }
        }
    }

    fun novoRecibo() {
        _form.value = ReciboFormState()
        _reciboSalvo.value = null
        _modo.value = ReciboModo.FORMULARIO
    }

    fun salvarArquivo(bytes: ByteArray, extensao: String) {
        val nomeBase = "recibo_${_reciboSalvo.value?.documento?.numero ?: "novo"}"
        viewModelScope.launch {
            runCatching {
                val arquivo = FileKit.openFileSaver(suggestedName = nomeBase, extension = extensao)
                arquivo?.write(bytes)
                arquivo
            }.onSuccess {
                _mensagem.value = if (it != null) "Arquivo salvo" else null
            }.onFailure {
                it.printStackTrace()
                _mensagem.value = "Não foi possível salvar o arquivo"
            }
        }
    }

    fun compartilhar(bytes: ByteArray, extensao: String) {
        val numero = _reciboSalvo.value?.documento?.numero ?: "novo"
        val mimeType = if (extensao == "pdf") MimeTypes.PDF else MimeTypes.PNG
        viewModelScope.launch {
            runCatching {
                shareController.compartilhar(bytes, "recibo_$numero.$extensao", mimeType)
            }.onFailure {
                it.printStackTrace()
                _mensagem.value = "Não foi possível compartilhar o arquivo"
            }
        }
    }

    fun mensagemExibida() {
        _mensagem.value = null
    }
}
