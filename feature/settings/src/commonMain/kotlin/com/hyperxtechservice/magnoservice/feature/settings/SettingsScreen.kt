@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormTextField
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import com.hyperxtechservice.magnoservice.core.designsystem.components.decodeImageBitmap
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = koinViewModel()) {
    val perfil by viewModel.estado.collectAsState()
    val salvando by viewModel.salvando.collectAsState()
    val scope = rememberCoroutineScope()

    val logoPicker = rememberFilePickerLauncher(type = FileKitType.Image) { arquivo ->
        if (arquivo != null) {
            scope.launch {
                viewModel.atualizarLogo(arquivo.readBytes())
            }
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Dados da empresa") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            perfil.logoBytes?.let { bytes ->
                Image(
                    bitmap = decodeImageBitmap(bytes),
                    contentDescription = "Logo da empresa",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(96.dp).align(Alignment.CenterHorizontally)
                )
            }
            PrimaryButton(text = "Escolher logo", onClick = { logoPicker.launch() })

            FormTextField(value = perfil.nome, onValueChange = viewModel::atualizarNome, label = "Nome da empresa")
            FormTextField(value = perfil.documento, onValueChange = viewModel::atualizarDocumento, label = "CNPJ / CPF")
            FormTextField(value = perfil.endereco, onValueChange = viewModel::atualizarEndereco, label = "Endereço")
            FormTextField(value = perfil.telefone, onValueChange = viewModel::atualizarTelefone, label = "Telefone")

            if (salvando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                PrimaryButton(text = "Salvar", onClick = viewModel::salvar)
            }
        }
    }
}
