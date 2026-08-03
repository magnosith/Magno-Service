@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, kotlin.time.ExperimentalTime::class)
package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormDropdown
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormTextField
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import com.hyperxtechservice.magnoservice.core.export.rememberDocumentCaptureController
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReciboScreen(onVoltar: () -> Unit, viewModel: ReciboViewModel = koinViewModel()) {
    val modo by viewModel.modo.collectAsState()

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
                ReciboModo.PREVIEW, ReciboModo.SALVO -> ReciboPreview(viewModel)
            }
        }
    }
}

@Composable
private fun ReciboFormulario(viewModel: ReciboViewModel) {
    val form by viewModel.form.collectAsState()
    val clientes by viewModel.clientes.collectAsState()

    LaunchedEffect(clientes) {
        if (form.clienteId == null && clientes.isNotEmpty()) {
            viewModel.atualizarForm { it.copy(clienteId = clientes.first().id) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.md).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        if (clientes.isEmpty()) {
            Text("Cadastre um cliente antes de emitir um recibo.")
        } else {
            FormDropdown(
                label = "Cliente",
                options = clientes,
                selected = clientes.firstOrNull { it.id == form.clienteId } ?: clientes.first(),
                optionLabel = { it.nome },
                onSelected = { cliente -> viewModel.atualizarForm { it.copy(clienteId = cliente.id) } }
            )
        }

        FormTextField(
            value = form.valorTexto,
            onValueChange = { v -> viewModel.atualizarForm { it.copy(valorTexto = v) } },
            label = "Valor (R$)"
        )
        FormTextField(
            value = form.referenteA,
            onValueChange = { v -> viewModel.atualizarForm { it.copy(referenteA = v) } },
            label = "Referente a"
        )
        FormDropdown(
            label = "Forma de pagamento",
            options = FormaPagamento.entries,
            selected = form.formaPagamento,
            optionLabel = { it.rotulo },
            onSelected = { forma -> viewModel.atualizarForm { it.copy(formaPagamento = forma) } }
        )

        form.erro?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }

        PrimaryButton(text = "Ver prévia", onClick = viewModel::irParaPreview, enabled = clientes.isNotEmpty())
    }
}

@Composable
private fun ReciboPreview(viewModel: ReciboViewModel) {
    val form by viewModel.form.collectAsState()
    val empresa by viewModel.empresa.collectAsState()
    val modo by viewModel.modo.collectAsState()
    val mensagem by viewModel.mensagem.collectAsState()
    val cliente = viewModel.clienteSelecionado()
    val captureController = rememberDocumentCaptureController()
    val scope = rememberCoroutineScope()

    val numero = viewModel.reciboSalvo.collectAsState().value?.documento?.numero ?: "Prévia"
    val dataTexto = remember(modo) {
        kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date.toString()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(Spacing.md).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (cliente != null) {
            ReciboTemplate(
                numero = numero,
                cliente = cliente,
                valor = form.valor,
                referenteA = form.referenteA,
                formaPagamento = form.formaPagamento,
                dataTexto = dataTexto,
                empresa = empresa,
                modifier = Modifier.fillMaxWidth().then(captureController.captureModifier)
            )
        }

        mensagem?.let { Text(it) }

        when (modo) {
            ReciboModo.PREVIEW -> {
                PrimaryButton(text = "Salvar recibo", onClick = viewModel::salvar)
                OutlinedButton(onClick = viewModel::voltarParaFormulario, modifier = Modifier.fillMaxWidth()) {
                    Text("Editar")
                }
            }
            ReciboModo.SALVO -> {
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
            }
            ReciboModo.FORMULARIO -> Unit
        }
    }
}
