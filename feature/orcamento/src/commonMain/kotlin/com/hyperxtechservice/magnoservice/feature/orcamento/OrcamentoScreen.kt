@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice.feature.orcamento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Placeholder: orçamento vai replicar exatamente o padrão de feature:recibo (formulário, template, salvar, compartilhar, histórico). */
@Composable
fun OrcamentoScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Orçamentos") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Em breve")
        }
    }
}
