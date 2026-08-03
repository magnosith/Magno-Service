package com.hyperxtechservice.magnoservice.feature.cliente

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.savedstate.read

object ClienteRoutes {
    const val LISTA = "cliente/lista"
    const val FORM_NOVO = "cliente/form"
    const val FORM_EDITAR = "cliente/form/{clienteId}"
    const val DETALHE = "cliente/{clienteId}"

    fun formEditar(clienteId: String) = "cliente/form/$clienteId"
    fun detalhe(clienteId: String) = "cliente/$clienteId"
}

fun NavGraphBuilder.clienteGraph(navController: NavController) {
    composable(ClienteRoutes.LISTA) {
        ClienteListScreen(
            onClienteClick = { id -> navController.navigate(ClienteRoutes.detalhe(id)) },
            onNovoClienteClick = { navController.navigate(ClienteRoutes.FORM_NOVO) }
        )
    }
    composable(ClienteRoutes.FORM_NOVO) {
        ClienteFormScreen(clienteId = null, onSalvo = { navController.popBackStack() })
    }
    composable(
        ClienteRoutes.FORM_EDITAR,
        arguments = listOf(navArgument("clienteId") { type = NavType.StringType })
    ) { backStackEntry ->
        val clienteId = backStackEntry.arguments?.read { getStringOrNull("clienteId") }
        ClienteFormScreen(clienteId = clienteId, onSalvo = { navController.popBackStack() })
    }
    composable(
        ClienteRoutes.DETALHE,
        arguments = listOf(navArgument("clienteId") { type = NavType.StringType })
    ) { backStackEntry ->
        val clienteId = requireNotNull(backStackEntry.arguments?.read { getStringOrNull("clienteId") })
        ClienteDetalheScreen(clienteId = clienteId, onVoltar = { navController.popBackStack() })
    }
}
