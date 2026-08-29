package com.hyperxtechservice.magnoservice.core.data.model

import com.hyperxtechservice.magnoservice.core.common.DocType
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.ParcelasCartao
import kotlinx.datetime.Instant

data class Cliente(
    val id: String,
    val nome: String,
    val documento: String,
    val telefone: String,
    val email: String,
    val endereco: String,
    val criadoEm: Instant
)

data class EmpresaPerfil(
    val nome: String,
    val documento: String,
    val endereco: String,
    val telefone: String,
    val logoBytes: ByteArray?,
    val inscricaoEstadual: String = "",
    val inscricaoMunicipal: String = "",
    val email: String = "",
    val responsavelNome: String = "",
    val responsavelCargo: String = "",
    val assinaturaBytes: ByteArray? = null
) {
    companion object {
        val VAZIO = EmpresaPerfil(nome = "", documento = "", endereco = "", telefone = "", logoBytes = null)
    }
}

data class Documento(
    val id: String,
    val tipo: DocType,
    val numero: String,
    val clienteId: String,
    val descricao: String,
    val valor: Double,
    val criadoEm: Instant,
    val caminhoArquivo: String?
)

data class ReciboItem(
    val descricao: String,
    val valor: Double
)

data class ReciboDetalhe(
    val documentoId: String,
    val formaPagamento: FormaPagamento,
    val parcelas: ParcelasCartao = ParcelasCartao.A_VISTA,
    val observacao: String = "",
    val itens: List<ReciboItem> = emptyList()
)

data class Recibo(
    val documento: Documento,
    val detalhe: ReciboDetalhe
)
