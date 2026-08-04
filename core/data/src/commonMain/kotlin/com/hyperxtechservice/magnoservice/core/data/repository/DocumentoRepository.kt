package com.hyperxtechservice.magnoservice.core.data.repository

import com.hyperxtechservice.magnoservice.core.common.DocType
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.formatarNumeroDocumento
import com.hyperxtechservice.magnoservice.core.common.novoId
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.data.model.Recibo
import com.hyperxtechservice.magnoservice.core.data.model.ReciboDetalhe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface DocumentoRepository {
    fun observarPorCliente(clienteId: String): Flow<List<Documento>>
    fun observarPorTipo(tipo: DocType): Flow<List<Documento>>
    suspend fun buscarRecibo(documentoId: String): Recibo?
    suspend fun salvarRecibo(
        clienteId: String,
        descricao: String,
        valor: Double,
        formaPagamento: FormaPagamento,
        referenteA: String,
        observacao: String = ""
    ): Recibo
    suspend fun registrarArquivoExportado(documentoId: String, caminho: String)
}

@OptIn(ExperimentalTime::class)
class DocumentoRepositoryImpl(private val db: MagnoServiceDatabase) : DocumentoRepository {

    override fun observarPorCliente(clienteId: String): Flow<List<Documento>> =
        db.documentoQueries.selecionarPorCliente(clienteId)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observarPorTipo(tipo: DocType): Flow<List<Documento>> =
        db.documentoQueries.selecionarPorTipo(tipo.name)
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun buscarRecibo(documentoId: String): Recibo? = withContext(Dispatchers.Default) {
        val documento = db.documentoQueries.selecionarPorId(documentoId).executeAsOneOrNull()?.toDomain() ?: return@withContext null
        val detalhe = db.reciboQueries.selecionarPorDocumentoId(documentoId).executeAsOneOrNull() ?: return@withContext null
        Recibo(
            documento = documento,
            detalhe = ReciboDetalhe(
                documentoId = detalhe.documentoId,
                formaPagamento = FormaPagamento.valueOf(detalhe.formaPagamento),
                referenteA = detalhe.referenteA,
                observacao = detalhe.observacao
            )
        )
    }

    override suspend fun salvarRecibo(
        clienteId: String,
        descricao: String,
        valor: Double,
        formaPagamento: FormaPagamento,
        referenteA: String,
        observacao: String
    ): Recibo = withContext(Dispatchers.Default) {
        val atual = db.documentoQueries.buscarSequencial(DocType.RECIBO.name).executeAsOneOrNull() ?: 0
        val sequencial = atual + 1
        db.documentoQueries.definirSequencial(DocType.RECIBO.name, sequencial)
        val numero = formatarNumeroDocumento(DocType.RECIBO, sequencial)
        val id = novoId()
        val criadoEm = Clock.System.now()

        db.documentoQueries.inserir(
            id, DocType.RECIBO.name, numero, clienteId, descricao, valor, criadoEm.toString(), null
        )
        db.reciboQueries.inserir(id, formaPagamento.name, referenteA, observacao)

        Recibo(
            documento = Documento(id, DocType.RECIBO, numero, clienteId, descricao, valor, criadoEm, null),
            detalhe = ReciboDetalhe(id, formaPagamento, referenteA, observacao)
        )
    }

    override suspend fun registrarArquivoExportado(documentoId: String, caminho: String) {
        withContext(Dispatchers.Default) {
            db.documentoQueries.atualizarCaminhoArquivo(caminho, documentoId)
        }
    }

    private fun com.hyperxtechservice.magnoservice.core.data.db.Documento.toDomain() = Documento(
        id = id,
        tipo = DocType.valueOf(tipo),
        numero = numero,
        clienteId = clienteId,
        descricao = descricao,
        valor = valor,
        criadoEm = Instant.parse(criadoEm),
        caminhoArquivo = caminhoArquivo
    )
}
