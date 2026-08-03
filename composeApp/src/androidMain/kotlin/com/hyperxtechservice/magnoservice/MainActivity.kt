package com.hyperxtechservice.magnoservice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hyperxtechservice.magnoservice.di.appModules
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.error.KoinApplicationAlreadyStartedException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FileKit.init(this)

        try {
            startKoin {
                androidContext(applicationContext)
                modules(appModules())
            }
        } catch (_: KoinApplicationAlreadyStartedException) {
            // Koin já foi iniciado (ex.: Activity recriada).
        }

        enableEdgeToEdge()
        setContent {
            App()
        }
    }
}
