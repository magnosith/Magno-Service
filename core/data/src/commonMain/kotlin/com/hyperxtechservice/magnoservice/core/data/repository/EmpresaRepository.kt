package com.hyperxtechservice.magnoservice.core.data.repository

import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase
import com.hyperxtechservice.magnoservice.core.data.model.EmpresaPerfil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull

interface EmpresaRepository {
    fun observar(): Flow<EmpresaPerfil>
    suspend fun salvar(perfil: EmpresaPerfil)
}

class EmpresaRepositoryImpl(private val db: MagnoServiceDatabase) : EmpresaRepository {

    override fun observar(): Flow<EmpresaPerfil> =
        db.empresaPerfilQueries.selecionar()
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { row ->
                if (row == null) {
                    EmpresaPerfil.VAZIO
                } else {
                    EmpresaPerfil(
                        nome = row.nome,
                        documento = row.documento,
                        endereco = row.endereco,
                        telefone = row.telefone,
                        logoBytes = row.logoBytes,
                        inscricaoEstadual = row.inscricaoEstadual,
                        inscricaoMunicipal = row.inscricaoMunicipal,
                        email = row.email,
                        responsavelNome = row.responsavelNome,
                        responsavelCargo = row.responsavelCargo,
                        assinaturaBytes = row.assinaturaBytes
                    )
                }
            }

    override suspend fun salvar(perfil: EmpresaPerfil) {
        withContext(Dispatchers.Default) {
            db.empresaPerfilQueries.salvar(
                perfil.nome,
                perfil.documento,
                perfil.endereco,
                perfil.telefone,
                perfil.logoBytes,
                perfil.inscricaoEstadual,
                perfil.inscricaoMunicipal,
                perfil.email,
                perfil.responsavelNome,
                perfil.responsavelCargo,
                perfil.assinaturaBytes
            )
        }
    }
}
