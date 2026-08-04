package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.EmpresaPerfil
import com.hyperxtechservice.magnoservice.core.designsystem.components.DocumentTemplateFrame
import com.hyperxtechservice.magnoservice.core.designsystem.components.EmpresaTemplateInfo

@Composable
fun ReciboTemplate(
    numero: String,
    cliente: Cliente,
    valor: Double,
    referenteA: String,
    observacao: String,
    formaPagamento: FormaPagamento,
    dataPorExtenso: String,
    empresa: EmpresaPerfil,
    modifier: Modifier = Modifier
) {
    DocumentTemplateFrame(
        titulo = "Recibo",
        numero = numero,
        empresa = EmpresaTemplateInfo(
            nome = empresa.nome,
            documento = empresa.documento,
            endereco = empresa.endereco,
            telefone = empresa.telefone,
            logoBytes = empresa.logoBytes
        ),
        modifier = modifier
    ) {
        Text("Cliente: ${cliente.nome}", style = MaterialTheme.typography.bodyLarge)
        Text("${cliente.documento}", style = MaterialTheme.typography.bodyMedium)
        Text(cliente.endereco, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Recebi de ${cliente.nome} a quantia de R$ ${formatarValor(valor)}, referente a: $referenteA.",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text("Forma de pagamento: ${formaPagamento.rotulo}", style = MaterialTheme.typography.bodyMedium)

        if (observacao.isNotBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Observação: $observacao", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(dataPorExtenso, style = MaterialTheme.typography.bodyMedium)

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(4.dp))
        Text(empresa.nome, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium))
    }
}

fun formatarValor(valor: Double): String {
    val centavos = kotlin.math.round(valor * 100).toLong()
    val inteiro = centavos / 100
    val fracao = (centavos % 100).let { if (it < 0) -it else it }
    return "$inteiro,${fracao.toString().padStart(2, '0')}"
}
