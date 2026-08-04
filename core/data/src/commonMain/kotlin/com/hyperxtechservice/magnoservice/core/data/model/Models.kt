package com.hyperxtechservice.magnoservice.core.data.model

import com.hyperxtechservice.magnoservice.core.common.DocType
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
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
    val logoBytes: ByteArray?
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

data class ReciboDetalhe(
    val documentoId: String,
    val formaPagamento: FormaPagamento,
    val referenteA: String,
    val observacao: String = ""
)

data class Recibo(
    val documento: Documento,
    val detalhe: ReciboDetalhe
)
