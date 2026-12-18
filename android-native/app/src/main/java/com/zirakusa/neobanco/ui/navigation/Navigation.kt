package com.zirakusa.neobanco.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zirakusa.neobanco.ui.screens.*
import com.zirakusa.neobanco.ui.viewmodel.NeobancoViewModel

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Tarjetas : Screen("tarjetas")
    object Boveda : Screen("boveda")
    object Metas : Screen("metas")
    object Prestamos : Screen("prestamos")
    object Puntos : Screen("puntos")
    object Seguros : Screen("seguros")
    object Perfil : Screen("perfil")
}

@Composable
fun NeobancoNavHost(
    viewModel: NeobancoViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = viewModel,
                onNavigate = { screen -> navController.navigate(screen) }
            )
        }

        composable(Screen.Tarjetas.route) {
            TarjetasScreen(
                viewModel = viewModel,
                onNavigate = { screen -> navController.navigate(screen) }
            )
        }

        composable(Screen.Boveda.route) {
            BovedaScreen(viewModel = viewModel)
        }

        composable(Screen.Metas.route) {
            MetasScreen(viewModel = viewModel)
        }

        composable(Screen.Prestamos.route) {
            PrestamosScreen(viewModel = viewModel)
        }

        composable(Screen.Puntos.route) {
            PuntosScreen(viewModel = viewModel)
        }

        composable(Screen.Seguros.route) {
            SegurosScreen()
        }

        composable(Screen.Perfil.route) {
            PerfilScreen(viewModel = viewModel)
        }
    }
}
