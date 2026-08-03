package com.hyperxtechservice.magnoservice.feature.laudo

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

object LaudoRoutes {
    const val HOME = "laudo/home"
}

fun NavGraphBuilder.laudoGraph() {
    composable(LaudoRoutes.HOME) {
        LaudoScreen()
    }
}
