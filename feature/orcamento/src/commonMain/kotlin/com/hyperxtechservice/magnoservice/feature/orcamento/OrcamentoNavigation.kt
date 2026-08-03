package com.hyperxtechservice.magnoservice.feature.orcamento

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object OrcamentoRoutes {
    const val HOME = "orcamento/home"
}

fun NavGraphBuilder.orcamentoGraph() {
    composable(OrcamentoRoutes.HOME) {
        OrcamentoScreen()
    }
}
