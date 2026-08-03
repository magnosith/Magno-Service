@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.laudo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Placeholder: laudo vai replicar exatamente o padrão de feature:recibo (formulário, template, salvar, compartilhar, histórico). */
@Composable
fun LaudoScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Laudos") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Em breve")
        }
    }
}
