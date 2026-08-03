package com.hyperxtechservice.magnoservice.di

import com.hyperxtechservice.magnoservice.core.data.di.dataModule
import com.hyperxtechservice.magnoservice.core.data.di.platformDataModule
import com.hyperxtechservice.magnoservice.core.export.platformExportModule
import com.hyperxtechservice.magnoservice.feature.cliente.clienteModule
import com.hyperxtechservice.magnoservice.feature.recibo.reciboModule
import com.hyperxtechservice.magnoservice.feature.settings.settingsModule
import org.koin.core.module.Module

/** Módulos comuns a todas as plataformas. Cada plataforma soma os seus (context do Android, etc). */
fun appModules(): List<Module> = listOf(
    dataModule,
    platformDataModule(),
    platformExportModule(),
    settingsModule,
    clienteModule,
    reciboModule
)
