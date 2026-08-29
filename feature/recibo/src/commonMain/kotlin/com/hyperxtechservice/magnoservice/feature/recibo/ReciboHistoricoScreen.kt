@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hyperxtechservice.magnoservice.core.common.formatarDataHora
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.ConfirmationDialog
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormDropdown
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReciboHistoricoScreen(
    onNovoRecibo: () -> Unit,
    onAbrirRecibo: (String) -> Unit,
    viewModel: ReciboHistoricoViewModel = koinViewModel()
) {
    val recibos by viewModel.recibos.collectAsState()
    val clientes by viewModel.clientes.collectAsState()
    val filtro by viewModel.filtroClienteId.collectAsState()
    var documentoParaExcluir by remember { mutableStateOf<Documento?>(null) }

    documentoParaExcluir?.let { documento ->
        ConfirmationDialog(
            titulo = "Excluir recibo?",
            mensagem = "O recibo ${documento.numero} será excluído permanentemente. Essa ação não pode ser desfeita.",
            onConfirmar = {
                viewModel.excluirRecibo(documento.id)
                documentoParaExcluir = null
            },
            onDismiss = { documentoParaExcluir = null }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Recibos emitidos") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNovoRecibo) {
                Icon(Icons.Filled.Add, contentDescription = "Novo recibo")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md)) {
            if (clientes.isNotEmpty()) {
                val opcoes = listOf<com.hyperxtechservice.magnoservice.core.data.model.Cliente?>(null) + clientes
                FormDropdown(
                    label = "Filtrar por cliente",
                    options = opcoes,
                    selected = clientes.firstOrNull { it.id == filtro },
                    optionLabel = { it?.nome ?: "Todos os clientes" },
                    onSelected = { viewModel.filtrarPorCliente(it?.id) }
                )
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(recibos, key = { it.id }) { documento ->
                    val nomeCliente = clientes.firstOrNull { it.id == documento.clienteId }?.nome ?: "Cliente não encontrado"
                    ReciboRow(
                        documento = documento,
                        nomeCliente = nomeCliente,
                        onClick = { onAbrirRecibo(documento.id) },
                        onExcluir = { documentoParaExcluir = documento }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReciboRow(documento: Documento, nomeCliente: String, onClick: () -> Unit, onExcluir: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(modifier = Modifier.padding(Spacing.md).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(documento.numero, style = MaterialTheme.typography.titleMedium)
                Text(nomeCliente)
                Text(documento.descricao)
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.align(Alignment.CenterVertically).width(140.dp)
            ) {
                Text(formatarDataHora(documento.criadoEm), style = MaterialTheme.typography.labelSmall)
                Text("R$ ${formatarValor(documento.valor)}", style = MaterialTheme.typography.titleMedium)
            }
            IconButton(onClick = onExcluir) {
                Icon(Icons.Filled.Delete, contentDescription = "Excluir recibo")
            }
        }
    }
}
