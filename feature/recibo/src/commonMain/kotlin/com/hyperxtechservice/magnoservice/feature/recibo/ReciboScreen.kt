@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, kotlin.time.ExperimentalTime::class)
package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.ParcelasCartao
import com.hyperxtechservice.magnoservice.core.common.formatarDataPorExtenso
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.ConfirmationDialog
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormDropdown
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormTextField
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import com.hyperxtechservice.magnoservice.core.export.rememberDocumentCaptureController
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReciboScreen(
    documentoId: String? = null,
    onVoltar: () -> Unit,
    viewModel: ReciboViewModel = koinViewModel()
) {
    val modo by viewModel.modo.collectAsState()

    LaunchedEffect(documentoId) {
        if (documentoId != null) {
            viewModel.carregarRecibo(documentoId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recibo") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (modo) {
                ReciboModo.FORMULARIO -> ReciboFormulario(viewModel)
                ReciboModo.PREVIEW, ReciboModo.SALVO -> ReciboPreview(viewModel, onVoltar)
            }
        }
    }
}

@Composable
private fun ReciboFormulario(viewModel: ReciboViewModel) {
    val form by viewModel.form.collectAsState()
    val clientes by viewModel.clientes.collectAsState()
    var mostrarNovoCliente by remember { mutableStateOf(false) }

    if (mostrarNovoCliente) {
        NovoClienteDialog(
            onSalvar = { nome, documento, telefone, email, endereco ->
                viewModel.criarCliente(nome, documento, telefone, email, endereco)
                mostrarNovoCliente = false
            },
            onDismiss = { mostrarNovoCliente = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.md).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        val clienteSelecionado = clientes.firstOrNull { it.id == form.clienteId }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FormDropdown(
                label = "Cliente",
                options = clientes,
                selected = clienteSelecionado,
                optionLabel = { it?.nome ?: "Selecione..." },
                onSelected = { cliente ->
                    cliente?.let { viewModel.atualizarForm { f -> f.copy(clienteId = it.id) } }
                },
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { mostrarNovoCliente = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Novo cliente")
            }
        }
        if (clientes.isEmpty()) {
            Text(
                "Nenhum cliente cadastrado ainda — toque no + para criar um.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Text("Itens", style = MaterialTheme.typography.titleMedium)
        form.itens.forEachIndexed { indice, item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormTextField(
                    value = item.descricao,
                    onValueChange = { v -> viewModel.atualizarItem(indice) { it.copy(descricao = v) } },
                    label = "Descrição",
                    modifier = Modifier.weight(2f)
                )
                FormTextField(
                    value = item.valorTexto,
                    onValueChange = { v -> viewModel.atualizarItem(indice) { it.copy(valorTexto = v) } },
                    label = "Valor (R$)",
                    modifier = Modifier.weight(1f)
                )
                if (form.itens.size > 1) {
                    IconButton(onClick = { viewModel.removerItem(indice) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Remover item")
                    }
                }
            }
        }
        OutlinedButton(onClick = viewModel::adicionarItem, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Text(" Adicionar item")
        }
        Text(
            "Total: R$ ${formatarValor(form.valorTotal)}",
            style = MaterialTheme.typography.titleMedium
        )
        FormTextField(
            value = form.observacao,
            onValueChange = { v -> viewModel.atualizarForm { it.copy(observacao = v) } },
            label = "Observação (opcional)",
            singleLine = false
        )
        FormDropdown(
            label = "Forma de pagamento",
            options = FormaPagamento.entries,
            selected = form.formaPagamento,
            optionLabel = { it.rotulo },
            onSelected = { forma ->
                viewModel.atualizarForm {
                    it.copy(
                        formaPagamento = forma,
                        parcelas = if (forma == FormaPagamento.CARTAO_CREDITO) it.parcelas else ParcelasCartao.A_VISTA
                    )
                }
            }
        )
        if (form.formaPagamento == FormaPagamento.CARTAO_CREDITO) {
            FormDropdown(
                label = "Parcelas",
                options = ParcelasCartao.entries,
                selected = form.parcelas,
                optionLabel = { it.rotulo },
                onSelected = { parcelas -> viewModel.atualizarForm { it.copy(parcelas = parcelas) } }
            )
        }

        form.erro?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }

        PrimaryButton(text = "Ver prévia", onClick = viewModel::irParaPreview)
    }
}

@Composable
private fun ReciboPreview(viewModel: ReciboViewModel, onVoltar: () -> Unit) {
    val form by viewModel.form.collectAsState()
    val empresa by viewModel.empresa.collectAsState()
    val modo by viewModel.modo.collectAsState()
    val mensagem by viewModel.mensagem.collectAsState()
    val cliente = viewModel.clienteSelecionado()
    val captureController = rememberDocumentCaptureController()
    val scope = rememberCoroutineScope()
    var mostrarConfirmacaoExclusao by remember { mutableStateOf(false) }

    val reciboSalvo by viewModel.reciboSalvo.collectAsState()
    val numero = reciboSalvo?.documento?.numero ?: "Prévia"
    val dataPorExtenso = remember(reciboSalvo) {
        val instante = reciboSalvo?.documento?.criadoEm ?: kotlin.time.Clock.System.now()
        formatarDataPorExtenso(instante)
    }

    if (mostrarConfirmacaoExclusao) {
        ConfirmationDialog(
            titulo = "Excluir recibo?",
            mensagem = "O recibo ${reciboSalvo?.documento?.numero.orEmpty()} será excluído permanentemente. Essa ação não pode ser desfeita.",
            onConfirmar = {
                mostrarConfirmacaoExclusao = false
                viewModel.excluirRecibo(aoConcluir = onVoltar)
            },
            onDismiss = { mostrarConfirmacaoExclusao = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.md).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (cliente != null) {
            ReciboTemplate(
                numero = numero,
                cliente = cliente,
                itens = form.itens.map {
                    com.hyperxtechservice.magnoservice.core.data.model.ReciboItem(it.descricao, it.valor)
                },
                observacao = form.observacao,
                formaPagamento = form.formaPagamento,
                parcelas = form.parcelas,
                dataPorExtenso = dataPorExtenso,
                empresa = empresa,
                modifier = Modifier.fillMaxWidth().then(captureController.captureModifier)
            )
        }

        mensagem?.let { Text(it) }
        form.erro?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        when (modo) {
            ReciboModo.PREVIEW -> {
                val textoSalvar = if (reciboSalvo != null) "Salvar alterações" else "Salvar recibo"
                PrimaryButton(text = textoSalvar, onClick = viewModel::salvar)
                OutlinedButton(onClick = viewModel::voltarParaFormulario, modifier = Modifier.fillMaxWidth()) {
                    Text("Editar")
                }
            }
            ReciboModo.SALVO -> {
                OutlinedButton(onClick = viewModel::voltarParaFormulario, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Text(" Editar")
                }
                PrimaryButton(
                    text = "Salvar como imagem",
                    onClick = { scope.launch { viewModel.salvarArquivo(captureController.capturarComoPng(), "png") } }
                )
                PrimaryButton(
                    text = "Salvar como PDF",
                    onClick = { scope.launch { viewModel.salvarArquivo(captureController.capturarComoPdf(), "pdf") } }
                )
                OutlinedButton(
                    onClick = { scope.launch { viewModel.compartilhar(captureController.capturarComoPdf(), "pdf") } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null)
                    Text(" Compartilhar")
                }
                OutlinedButton(onClick = viewModel::novoRecibo, modifier = Modifier.fillMaxWidth()) {
                    Text("Novo recibo")
                }
                OutlinedButton(
                    onClick = { mostrarConfirmacaoExclusao = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(" Excluir recibo", color = MaterialTheme.colorScheme.error)
                }
            }
            ReciboModo.FORMULARIO -> Unit
        }
    }
}

@Composable
private fun NovoClienteDialog(
    onSalvar: (nome: String, documento: String, telefone: String, email: String, endereco: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var documento by remember { mutableStateOf("") }
    var telefone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var endereco by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(Spacing.md).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text("Novo cliente", style = MaterialTheme.typography.titleMedium)
                FormTextField(value = nome, onValueChange = { nome = it }, label = "Nome")
                FormTextField(value = documento, onValueChange = { documento = it }, label = "CPF / CNPJ")
                FormTextField(value = telefone, onValueChange = { telefone = it }, label = "Telefone")
                FormTextField(value = email, onValueChange = { email = it }, label = "E-mail")
                FormTextField(value = endereco, onValueChange = { endereco = it }, label = "Endereço")
                PrimaryButton(
                    text = "Salvar",
                    onClick = { onSalvar(nome, documento, telefone, email, endereco) },
                    enabled = nome.isNotBlank()
                )
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar")
                }
            }
        }
    }
}
