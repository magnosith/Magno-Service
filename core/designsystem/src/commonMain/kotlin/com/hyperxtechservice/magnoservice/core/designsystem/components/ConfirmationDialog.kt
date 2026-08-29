package com.hyperxtechservice.magnoservice.core.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Diálogo genérico de confirmação para ações destrutivas (ex.: excluir um registro). */
@Composable
fun ConfirmationDialog(
    titulo: String,
    mensagem: String,
    textoConfirmar: String = "Excluir",
    textoCancelar: String = "Cancelar",
    onConfirmar: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titulo) },
        text = { Text(mensagem) },
        confirmButton = {
            TextButton(onClick = onConfirmar) {
                Text(textoConfirmar, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(textoCancelar)
            }
        }
    )
}
