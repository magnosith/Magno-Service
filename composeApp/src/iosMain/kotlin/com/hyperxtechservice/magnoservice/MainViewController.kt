package com.hyperxtechservice.magnoservice

import androidx.compose.ui.window.ComposeUIViewController
import com.hyperxtechservice.magnoservice.di.appModules
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    if (GlobalContext.getOrNull() == null) {
        startKoin {
            modules(appModules())
        }
    }
    return ComposeUIViewController { App() }
}
