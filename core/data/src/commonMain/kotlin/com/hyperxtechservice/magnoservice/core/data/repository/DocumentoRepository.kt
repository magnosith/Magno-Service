package com.hyperxtechservice.magnoservice.core.data.repository

import com.hyperxtechservice.magnoservice.core.common.DocType
import com.hyperxtechservice.magnoservice.core.common.FormaPagamento
import com.hyperxtechservice.magnoservice.core.common.ParcelasCartao
import com.hyperxtechservice.magnoservice.core.common.formatarNumeroDocumento
import com.hyperxtechservice.magnoservice.core.common.novoId
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase
import com.hyperxtechservice.magnoservice.core.data.model.Documento
import com.hyperxtechservice.magnoservice.core.data.model.Recibo
import com.hyperxtechservice.magnoservice.core.data.model.ReciboDetalhe
import com.hyperxtechservice.magnoservice.core.data.model.ReciboItem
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
        itens: List<ReciboItem>,
        formaPagamento: FormaPagamento,
        parcelas: ParcelasCartao = ParcelasCartao.A_VISTA,
        observacao: String = ""
    ): Recibo
    suspend fun atualizarRecibo(
        documentoId: String,
        clienteId: String,
        itens: List<ReciboItem>,
        formaPagamento: FormaPagamento,
        parcelas: ParcelasCartao = ParcelasCartao.A_VISTA,
        observacao: String = ""
    ): Recibo
    suspend fun registrarArquivoExportado(documentoId: String, caminho: String)
    suspend fun excluirRecibo(documentoId: String)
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
        val itens = db.reciboQueries.selecionarItensPorDocumentoId(documentoId).executeAsList()
            .map { ReciboItem(descricao = it.descricao, valor = it.valor) }
        Recibo(
            documento = documento,
            detalhe = ReciboDetalhe(
                documentoId = detalhe.documentoId,
                formaPagamento = FormaPagamento.valueOf(detalhe.formaPagamento),
                parcelas = ParcelasCartao.valueOf(detalhe.parcelas),
                observacao = detalhe.observacao,
                itens = itens
            )
        )
    }

    override suspend fun salvarRecibo(
        clienteId: String,
        itens: List<ReciboItem>,
        formaPagamento: FormaPagamento,
        parcelas: ParcelasCartao,
        observacao: String
    ): Recibo = withContext(Dispatchers.Default) {
        val id = novoId()
        val criadoEm = Clock.System.now()
        val valor = itens.sumOf { it.valor }
        val descricao = itens.joinToString("; ") { it.descricao }

        val numero = db.transactionWithResult {
            val atual = db.documentoQueries.buscarSequencial(DocType.RECIBO.name).executeAsOneOrNull() ?: 0
            val sequencial = atual + 1
            db.documentoQueries.definirSequencial(DocType.RECIBO.name, sequencial)
            val numeroCalculado = formatarNumeroDocumento(DocType.RECIBO, sequencial)

            db.documentoQueries.inserir(
                id, DocType.RECIBO.name, numeroCalculado, clienteId, descricao, valor, criadoEm.toString(), null
            )
            db.reciboQueries.inserir(id, formaPagamento.name, parcelas.name, observacao)
            itens.forEachIndexed { indice, item ->
                db.reciboQueries.inserirItem(id, indice.toLong(), item.descricao, item.valor)
            }
            numeroCalculado
        }

        Recibo(
            documento = Documento(id, DocType.RECIBO, numero, clienteId, descricao, valor, criadoEm, null),
            detalhe = ReciboDetalhe(id, formaPagamento, parcelas, observacao, itens)
        )
    }

    override suspend fun atualizarRecibo(
        documentoId: String,
        clienteId: String,
        itens: List<ReciboItem>,
        formaPagamento: FormaPagamento,
        parcelas: ParcelasCartao,
        observacao: String
    ): Recibo = withContext(Dispatchers.Default) {
        val existente = requireNotNull(db.documentoQueries.selecionarPorId(documentoId).executeAsOneOrNull()) {
            "Documento não encontrado: $documentoId"
        }
        val valor = itens.sumOf { it.valor }
        val descricao = itens.joinToString("; ") { it.descricao }

        db.transaction {
            db.documentoQueries.inserir(
                documentoId, DocType.RECIBO.name, existente.numero, clienteId, descricao, valor,
                existente.criadoEm, existente.caminhoArquivo
            )
            db.reciboQueries.inserir(documentoId, formaPagamento.name, parcelas.name, observacao)
            db.reciboQueries.removerItensPorDocumentoId(documentoId)
            itens.forEachIndexed { indice, item ->
                db.reciboQueries.inserirItem(documentoId, indice.toLong(), item.descricao, item.valor)
            }
        }

        Recibo(
            documento = Documento(
                documentoId, DocType.RECIBO, existente.numero, clienteId, descricao, valor,
                Instant.parse(existente.criadoEm), existente.caminhoArquivo
            ),
            detalhe = ReciboDetalhe(documentoId, formaPagamento, parcelas, observacao, itens)
        )
    }

    override suspend fun registrarArquivoExportado(documentoId: String, caminho: String) {
        withContext(Dispatchers.Default) {
            db.documentoQueries.atualizarCaminhoArquivo(caminho, documentoId)
        }
    }

    override suspend fun excluirRecibo(documentoId: String) {
        withContext(Dispatchers.Default) {
            db.transaction {
                db.reciboQueries.removerItensPorDocumentoId(documentoId)
                db.reciboQueries.removerDetalhePorDocumentoId(documentoId)
                db.documentoQueries.excluir(documentoId)
            }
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
