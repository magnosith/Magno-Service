package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.ParcelasCartao
import com.hyperxtechservice.magnoservice.core.common.valorPorExtenso
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import com.hyperxtechservice.magnoservice.core.data.model.EmpresaPerfil
import com.hyperxtechservice.magnoservice.core.data.model.ReciboItem
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.decodeImageBitmap
import kotlinx.datetime.Instant
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ReciboTemplate(
    numero: String,
    cliente: Cliente,
    itens: List<ReciboItem>,
    observacao: String,
    formaPagamento: FormaPagamento,
    parcelas: ParcelasCartao = ParcelasCartao.A_VISTA,
    dataPorExtenso: String,
    empresa: EmpresaPerfil,
    modifier: Modifier = Modifier
) {
    val total = itens.sumOf { it.valor }

    val estiloRodapeEmpresa = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.5.sp, lineHeight = 11.sp)
    val estiloTitulo = MaterialTheme.typography.titleLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold)
    val estiloNumero = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp)
    val estiloValorDestaque = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
    val estiloCorpo = MaterialTheme.typography.bodyLarge.copy(fontSize = 9.5.sp, lineHeight = 13.sp)
    val estiloSecundario = MaterialTheme.typography.bodyMedium.copy(fontSize = 8.5.sp, lineHeight = 11.sp)
    val estiloAssinatura = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp)

    Surface(
        modifier = modifier.fillMaxWidth().aspectRatio(FOLHA_A4_RAZAO),
        color = Color.White,
        contentColor = Color.Black
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = MARGEM_HORIZONTAL, vertical = MARGEM_VERTICAL)
        ) {

            empresa.logoBytes?.let { bytes ->
                Image(
                    bitmap = decodeImageBitmap(bytes),
                    contentDescription = "Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                )
            } ?: Text(
                empresa.nome,
                style = estiloTitulo,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Spacing.xs))

            Text(
                "${empresa.nome} CNPJ: ${empresa.documento} INS. EST.: ${empresa.inscricaoEstadual} INS. MUN. ${empresa.inscricaoMunicipal}",
                style = estiloRodapeEmpresa,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                empresa.endereco,
                style = estiloRodapeEmpresa,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "${empresa.telefone}, E-mail: ${empresa.email}",
                style = estiloRodapeEmpresa,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                "RECIBO",
                style = estiloTitulo,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                numero,
                style = estiloNumero,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                "R$ ${formatarValor(total)}",
                style = estiloValorDestaque,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                "Recebemos de ${cliente.nome}, o valor de R$ ${formatarValor(total)} " +
                    "(${valorPorExtenso(total)}), referente aos itens descritos abaixo:",
                style = estiloCorpo
            )

            Spacer(modifier = Modifier.height(Spacing.xs))

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                itens.forEach { item ->
                    Text(
                        "•  ${item.descricao} -> Valor: ${formatarValor(item.valor)}",
                        style = estiloCorpo
                    )
                }
            }

            if (observacao.isNotBlank()) {
                Spacer(modifier = Modifier.height(Spacing.xs))
                Text("Observação: $observacao", style = estiloSecundario)
            }

            val textoFormaPagamento = if (formaPagamento == FormaPagamento.CARTAO_CREDITO) {
                "${formaPagamento.rotulo} (${parcelas.rotulo})"
            } else {
                formaPagamento.rotulo
            }
            Spacer(modifier = Modifier.height(Spacing.xs))
            Text("Forma de pagamento: $textoFormaPagamento", style = estiloSecundario)

            Spacer(modifier = Modifier.weight(1f).heightIn(min = Spacing.md))

            Text(
                dataPorExtenso,
                style = estiloSecundario,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.End).width(160.dp)
            ) {
                val assinaturaBytes = empresa.assinaturaBytes
                if (assinaturaBytes != null) {
                    Image(
                        bitmap = decodeImageBitmap(assinaturaBytes),
                        contentDescription = "Assinatura",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(36.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(24.dp))
                }
                HorizontalDivider()
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "${empresa.responsavelNome} – ${empresa.responsavelCargo}",
                    style = estiloAssinatura,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** Largura/altura de uma folha A4 (210mm x 297mm) em retrato. */
private const val FOLHA_A4_RAZAO = 210f / 297f

/** Margens da folha, proporcionais às margens do recibo de referência. */
private val MARGEM_HORIZONTAL = 24.dp
private val MARGEM_VERTICAL = 16.dp

fun formatarValor(valor: Double): String {
    val centavos = kotlin.math.round(valor * 100).toLong()
    val inteiro = centavos / 100
    val fracao = (centavos % 100).let { if (it < 0) -it else it }
    return "$inteiro,${fracao.toString().padStart(2, '0')}"
}

@Preview(widthDp = 380, heightDp = 540)
@Composable
private fun ReciboTemplatePreview() {
    ReciboTemplate(
        numero = "REC-0001",
        cliente = Cliente(
            id = "preview",
            nome = "Evandro Balbi de Lima",
            documento = "123.456.789-00",
            telefone = "(92) 99999-0000",
            email = "evandro@example.com",
            endereco = "Rua Exemplo, 123 - Manaus/AM",
            criadoEm = Instant.fromEpochMilliseconds(0)
        ),
        itens = listOf(
            ReciboItem("01 Coifa completa com exaustor", 1950.0),
            ReciboItem("01 Cuba", 750.0),
            ReciboItem("01 Pegador de inox", 350.0)
        ),
        observacao = "Pagamento parcelado em 2x",
        formaPagamento = FormaPagamento.CARTAO_CREDITO,
        parcelas = ParcelasCartao.VEZES_3,
        dataPorExtenso = "Manaus, 15 de março de 2024.",
        empresa = EmpresaPerfil(
            nome = "Rosiete da Costa Lima Magno - ME",
            documento = "04.641.221.0001/08",
            endereco = "Rua Rio São Francisco Nº 06 - Armando Mendes, Manaus/AM",
            telefone = "(92) 99137-8960 / (92) 3342-9962",
            logoBytes = null,
            inscricaoEstadual = "04.225.163-0",
            inscricaoMunicipal = "44335401",
            email = "grupomagno.service@gmail.com",
            responsavelNome = "Mauro Magno Vieira",
            responsavelCargo = "Diretor de Vendas/Serviços",
            assinaturaBytes = null
        ),
        modifier = Modifier.padding(16.dp)
    )
}
