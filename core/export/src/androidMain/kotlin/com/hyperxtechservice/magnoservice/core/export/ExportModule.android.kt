package com.hyperxtechservice.magnoservice.core.export

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformExportModule(): Module = module {
    single { ShareController(androidContext()) }
}
