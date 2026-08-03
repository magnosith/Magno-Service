package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object ReciboRoutes {
    const val HISTORICO = "recibo/historico"
    const val NOVO = "recibo/novo"
}

fun NavGraphBuilder.reciboGraph(navController: NavController) {
    composable(ReciboRoutes.HISTORICO) {
        ReciboHistoricoScreen(onNovoRecibo = { navController.navigate(ReciboRoutes.NOVO) })
    }
    composable(ReciboRoutes.NOVO) {
        ReciboScreen(onVoltar = { navController.popBackStack() })
    }
}
