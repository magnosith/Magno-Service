@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.FormTextField
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import com.hyperxtechservice.magnoservice.core.designsystem.components.SignaturePad
import com.hyperxtechservice.magnoservice.core.designsystem.components.decodeImageBitmap
import com.hyperxtechservice.magnoservice.core.designsystem.components.rememberSignaturePadState
import com.hyperxtechservice.magnoservice.core.export.rememberDocumentCaptureController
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
            FormTextField(
                value = perfil.inscricaoEstadual,
                onValueChange = viewModel::atualizarInscricaoEstadual,
                label = "Inscrição estadual"
            )
            FormTextField(
                value = perfil.inscricaoMunicipal,
                onValueChange = viewModel::atualizarInscricaoMunicipal,
                label = "Inscrição municipal"
            )
            FormTextField(value = perfil.endereco, onValueChange = viewModel::atualizarEndereco, label = "Endereço")
            FormTextField(value = perfil.telefone, onValueChange = viewModel::atualizarTelefone, label = "Telefone")
            FormTextField(value = perfil.email, onValueChange = viewModel::atualizarEmail, label = "E-mail")
            FormTextField(
                value = perfil.responsavelNome,
                onValueChange = viewModel::atualizarResponsavelNome,
                label = "Nome do responsável (assinatura)"
            )
            FormTextField(
                value = perfil.responsavelCargo,
                onValueChange = viewModel::atualizarResponsavelCargo,
                label = "Cargo do responsável"
            )

            Text("Assinatura digital", style = MaterialTheme.typography.titleMedium)
            var mostrarAssinatura by remember { mutableStateOf(false) }
            perfil.assinaturaBytes?.let { bytes ->
                Image(
                    bitmap = decodeImageBitmap(bytes),
                    contentDescription = "Assinatura",
                    modifier = Modifier.fillMaxWidth().height(80.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                )
            }
            PrimaryButton(
                text = if (perfil.assinaturaBytes == null) "Desenhar assinatura" else "Refazer assinatura",
                onClick = { mostrarAssinatura = true }
            )
            if (perfil.assinaturaBytes != null) {
                OutlinedButton(
                    onClick = { viewModel.atualizarAssinatura(null) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Remover assinatura")
                }
            }
            if (mostrarAssinatura) {
                AssinaturaDialog(
                    onSalvar = { bytes ->
                        viewModel.atualizarAssinatura(bytes)
                        mostrarAssinatura = false
                    },
                    onDismiss = { mostrarAssinatura = false }
                )
            }

            if (salvando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                PrimaryButton(text = "Salvar", onClick = viewModel::salvar)
            }
        }
    }
}

@Composable
private fun AssinaturaDialog(onSalvar: (ByteArray) -> Unit, onDismiss: () -> Unit) {
    val padState = rememberSignaturePadState()
    val captureController = rememberDocumentCaptureController()
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                Text("Desenhe sua assinatura", style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                ) {
                    SignaturePad(
                        state = padState,
                        modifier = Modifier.fillMaxSize().then(captureController.captureModifier)
                    )
                }
                OutlinedButton(onClick = { padState.limpar() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Limpar")
                }
                PrimaryButton(
                    text = "Salvar assinatura",
                    enabled = !padState.vazio,
                    onClick = {
                        scope.launch {
                            onSalvar(captureController.capturarComoPng())
                        }
                    }
                )
                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancelar")
                }
            }
        }
    }
}
