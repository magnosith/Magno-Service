package com.hyperxtechservice.magnoservice.feature.cliente

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val clienteModule = module {
    viewModel { ClienteListViewModel(get()) }
    viewModel { ClienteFormViewModel(get()) }
    viewModel { (clienteId: String) -> ClienteDetalheViewModel(clienteId, get(), get()) }
}
