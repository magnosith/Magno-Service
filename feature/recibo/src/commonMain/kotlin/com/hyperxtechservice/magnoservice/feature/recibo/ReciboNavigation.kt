package com.hyperxtechservice.magnoservice.feature.recibo

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.savedstate.read

object ReciboRoutes {
    const val HISTORICO = "recibo/historico"
    const val NOVO = "recibo/novo"
    const val VISUALIZAR = "recibo/visualizar/{documentoId}"

    fun visualizar(documentoId: String) = "recibo/visualizar/$documentoId"
}

fun NavGraphBuilder.reciboGraph(navController: NavController) {
    composable(ReciboRoutes.HISTORICO) {
        ReciboHistoricoScreen(
            onNovoRecibo = { navController.navigate(ReciboRoutes.NOVO) },
            onAbrirRecibo = { documentoId -> navController.navigate(ReciboRoutes.visualizar(documentoId)) }
        )
    }
    composable(ReciboRoutes.NOVO) {
        ReciboScreen(onVoltar = { navController.popBackStack() })
    }
    composable(
        ReciboRoutes.VISUALIZAR,
        arguments = listOf(navArgument("documentoId") { type = NavType.StringType })
    ) { backStackEntry ->
        val documentoId = requireNotNull(backStackEntry.arguments?.read { getStringOrNull("documentoId") })
        ReciboScreen(documentoId = documentoId, onVoltar = { navController.popBackStack() })
    }
}
