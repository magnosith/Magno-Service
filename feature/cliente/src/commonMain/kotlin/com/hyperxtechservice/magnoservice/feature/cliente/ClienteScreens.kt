@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.cliente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormTextField
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun ClienteListScreen(
    onClienteClick: (String) -> Unit,
    onNovoClienteClick: () -> Unit,
    viewModel: ClienteListViewModel = koinViewModel()
) {
    val clientes by viewModel.clientes.collectAsState()
    val busca by viewModel.busca.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Clientes") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onNovoClienteClick) {
                Icon(Icons.Filled.Add, contentDescription = "Novo cliente")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md)) {
            FormTextField(value = busca, onValueChange = viewModel::buscar, label = "Buscar cliente")
            LazyColumn(
                contentPadding = PaddingValues(vertical = Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                items(clientes, key = { it.id }) { cliente ->
                    ClienteRow(cliente = cliente, onClick = { onClienteClick(cliente.id) })
                }
            }
        }
    }
}

@Composable
private fun ClienteRow(cliente: Cliente, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Text(cliente.nome)
            Text(cliente.telefone)
        }
    }
}

@Composable
fun ClienteFormScreen(
    clienteId: String?,
    onSalvo: () -> Unit,
    viewModel: ClienteFormViewModel = koinViewModel()
) {
    val estado by viewModel.estado.collectAsState()
    val salvo by viewModel.salvo.collectAsState()

    androidx.compose.runtime.LaunchedEffect(clienteId) {
        clienteId?.let { viewModel.carregar(it) }
    }
    androidx.compose.runtime.LaunchedEffect(salvo) {
        if (salvo) onSalvo()
    }

    Scaffold(topBar = { TopAppBar(title = { Text(if (clienteId == null) "Novo cliente" else "Editar cliente") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            FormTextField(value = estado.nome, onValueChange = { v -> viewModel.atualizar { it.copy(nome = v) } }, label = "Nome")
            FormTextField(value = estado.documento, onValueChange = { v -> viewModel.atualizar { it.copy(documento = v) } }, label = "CPF / CNPJ")
            FormTextField(value = estado.telefone, onValueChange = { v -> viewModel.atualizar { it.copy(telefone = v) } }, label = "Telefone")
            FormTextField(value = estado.email, onValueChange = { v -> viewModel.atualizar { it.copy(email = v) } }, label = "E-mail")
            FormTextField(value = estado.endereco, onValueChange = { v -> viewModel.atualizar { it.copy(endereco = v) } }, label = "Endereço")
            PrimaryButton(text = "Salvar", onClick = viewModel::salvar, enabled = estado.valido)
        }
    }
}

@Composable
fun ClienteDetalheScreen(
    clienteId: String,
    onVoltar: () -> Unit,
    viewModel: ClienteDetalheViewModel = koinViewModel(parameters = { parametersOf(clienteId) })
) {
    val cliente by viewModel.cliente.collectAsState()
    val documentos by viewModel.documentos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(cliente?.nome ?: "Cliente") },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md)) {
            Text("Documentos emitidos", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(documentos, key = { it.id }) { documento ->
                    DocumentoRow(documento)
                }
            }
        }
    }
}

@Composable
private fun DocumentoRow(documento: Documento) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.md)) {
            Text("${documento.tipo.rotulo} · ${documento.numero}")
            Text(documento.descricao)
        }
    }
}
