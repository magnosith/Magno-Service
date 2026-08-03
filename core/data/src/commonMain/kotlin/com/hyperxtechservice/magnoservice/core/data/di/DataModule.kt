package com.hyperxtechservice.magnoservice.core.data.di

import com.hyperxtechservice.magnoservice.core.data.DatabaseDriverFactory
import com.hyperxtechservice.magnoservice.core.data.db.MagnoServiceDatabase
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepository
import com.hyperxtechservice.magnoservice.core.data.repository.ClienteRepositoryImpl
import com.hyperxtechservice.magnoservice.core.data.repository.DocumentoRepository
import com.hyperxtechservice.magnoservice.core.data.repository.DocumentoRepositoryImpl
import com.hyperxtechservice.magnoservice.core.data.repository.EmpresaRepository
import com.hyperxtechservice.magnoservice.core.data.repository.EmpresaRepositoryImpl
import org.koin.core.module.Module
import org.koin.dsl.module

val dataModule = module {
    single { MagnoServiceDatabase(get<DatabaseDriverFactory>().createDriver()) }
    single<ClienteRepository> { ClienteRepositoryImpl(get()) }
    single<EmpresaRepository> { EmpresaRepositoryImpl(get()) }
    single<DocumentoRepository> { DocumentoRepositoryImpl(get()) }
}

/** Fornece o DatabaseDriverFactory específico da plataforma (precisa de Context no Android). */
expect fun platformDataModule(): Module
