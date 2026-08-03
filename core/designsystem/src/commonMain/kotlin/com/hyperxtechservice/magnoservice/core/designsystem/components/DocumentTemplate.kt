package com.hyperxtechservice.magnoservice.core.designsystem.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing

data class EmpresaTemplateInfo(
    val nome: String,
    val documento: String,
    val endereco: String,
    val telefone: String,
    val logoBytes: ByteArray?
)

/** Moldura visual reaproveitada por recibo, orçamento e laudo: cabeçalho com logo/empresa + slot de conteúdo + rodapé. */
@Composable
fun DocumentTemplateFrame(
    titulo: String,
    numero: String,
    empresa: EmpresaTemplateInfo,
    modifier: Modifier = Modifier,
    conteudo: @Composable ColumnScope.() -> Unit
) {
    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(empresa.nome, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text(empresa.documento, style = MaterialTheme.typography.bodyMedium)
                    Text(empresa.endereco, style = MaterialTheme.typography.bodyMedium)
                    Text(empresa.telefone, style = MaterialTheme.typography.bodyMedium)
                }
                empresa.logoBytes?.let { bytes ->
                    Image(
                        bitmap = decodeImageBitmap(bytes),
                        contentDescription = "Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(Spacing.md))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(titulo, style = MaterialTheme.typography.titleLarge)
                Text(numero, style = MaterialTheme.typography.titleMedium)
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            conteudo()
        }
    }
}
