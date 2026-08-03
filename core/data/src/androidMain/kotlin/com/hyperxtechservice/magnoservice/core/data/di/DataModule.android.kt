package com.hyperxtechservice.magnoservice.core.data.di

import com.hyperxtechservice.magnoservice.core.data.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single { DatabaseDriverFactory(androidContext()) }
}
