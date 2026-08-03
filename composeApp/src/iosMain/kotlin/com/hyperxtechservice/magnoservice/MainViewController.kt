package com.hyperxtechservice.magnoservice

import androidx.compose.ui.window.ComposeUIViewController
import com.hyperxtechservice.magnoservice.di.appModules
import org.koin.core.context.startKoin
import org.koin.core.error.KoinApplicationAlreadyStartedException
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    try {
        startKoin {
            modules(appModules())
        }
    } catch (_: KoinApplicationAlreadyStartedException) {
        // Koin já foi iniciado (ex.: view controller recriado).
    }
    return ComposeUIViewController { App() }
}
