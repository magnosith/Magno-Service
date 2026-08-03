package com.hyperxtechservice.magnoservice.core.data.repository

import com.hyperxtechservice.magnoservice.core.common.novoId
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase
import com.hyperxtechservice.magnoservice.core.data.model.Cliente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Instant
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

interface ClienteRepository {
    fun observarTodos(): Flow<List<Cliente>>
    suspend fun buscarPorId(id: String): Cliente?
    suspend fun salvar(nome: String, documento: String, telefone: String, email: String, endereco: String, id: String? = null): Cliente
    suspend fun excluir(id: String)
}

@OptIn(ExperimentalTime::class)
class ClienteRepositoryImpl(private val db: MagnoServiceDatabase) : ClienteRepository {

    override fun observarTodos(): Flow<List<Cliente>> =
        db.clienteQueries.selecionarTodos()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun buscarPorId(id: String): Cliente? = withContext(Dispatchers.Default) {
        db.clienteQueries.selecionarPorId(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun salvar(
        nome: String,
        documento: String,
        telefone: String,
        email: String,
        endereco: String,
        id: String?
    ): Cliente = withContext(Dispatchers.Default) {
        val clienteId = id ?: novoId()
        val criadoEm = if (id != null) {
            db.clienteQueries.selecionarPorId(id).executeAsOneOrNull()?.criadoEm
                ?: Clock.System.now().toString()
        } else {
            Clock.System.now().toString()
        }
        db.clienteQueries.inserir(clienteId, nome, documento, telefone, email, endereco, criadoEm)
        Cliente(clienteId, nome, documento, telefone, email, endereco, Instant.parse(criadoEm))
    }

    override suspend fun excluir(id: String) {
        withContext(Dispatchers.Default) {
            db.clienteQueries.excluir(id)
        }
    }

    private fun com.hyperxtechservice.magnoservice.core.data.db.Cliente.toDomain() = Cliente(
        id = id,
        nome = nome,
        documento = documento,
        telefone = telefone,
        email = email,
        endereco = endereco,
        criadoEm = Instant.parse(criadoEm)
    )
}
