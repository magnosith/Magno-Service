package com.hyperxtechservice.magnoservice.feature.recibo

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val reciboModule = module {
    viewModel { ReciboViewModel(get(), get(), get(), get()) }
    viewModel { ReciboHistoricoViewModel(get(), get()) }
}
