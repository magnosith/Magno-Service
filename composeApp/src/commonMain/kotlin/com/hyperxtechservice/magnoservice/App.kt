@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.hyperxtechservice.magnoservice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hyperxtechservice.magnoservice.core.designsystem.MagnoServiceTheme
import com.hyperxtechservice.magnoservice.core.designsystem.Spacing
import com.hyperxtechservice.magnoservice.core.designsystem.components.PrimaryButton
import com.hyperxtechservice.magnoservice.feature.cliente.ClienteRoutes
import com.hyperxtechservice.magnoservice.feature.cliente.clienteGraph
import com.hyperxtechservice.magnoservice.feature.laudo.LaudoRoutes
import com.hyperxtechservice.magnoservice.feature.laudo.laudoGraph
import com.hyperxtechservice.magnoservice.feature.orcamento.OrcamentoRoutes
import com.hyperxtechservice.magnoservice.feature.orcamento.orcamentoGraph
import com.hyperxtechservice.magnoservice.feature.recibo.ReciboRoutes
import com.hyperxtechservice.magnoservice.feature.recibo.reciboGraph
import com.hyperxtechservice.magnoservice.feature.settings.SettingsScreen

private object HomeRoutes {
    const val HOME = "home"
    const val CONFIGURACOES = "configuracoes"
}

@Composable
fun App() {
    MagnoServiceTheme {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = HomeRoutes.HOME) {
            composable(HomeRoutes.HOME) { HomeScreen(navController) }
            composable(HomeRoutes.CONFIGURACOES) { SettingsScreen() }
            clienteGraph(navController)
            reciboGraph(navController)
            orcamentoGraph()
            laudoGraph()
        }
    }
}

@Composable
private fun HomeScreen(navController: NavHostController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Magno Service") }) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Spacing.md),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            PrimaryButton(text = "Recibos", onClick = { navController.navigate(ReciboRoutes.HISTORICO) })
            PrimaryButton(text = "Orçamentos", onClick = { navController.navigate(OrcamentoRoutes.HOME) })
            PrimaryButton(text = "Laudos", onClick = { navController.navigate(LaudoRoutes.HOME) })
            PrimaryButton(text = "Clientes", onClick = { navController.navigate(ClienteRoutes.LISTA) })
            PrimaryButton(text = "Dados da empresa", onClick = { navController.navigate(HomeRoutes.CONFIGURACOES) })
        }
    }
}
