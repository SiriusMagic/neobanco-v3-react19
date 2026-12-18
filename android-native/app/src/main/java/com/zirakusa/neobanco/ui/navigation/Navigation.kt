package com.zirakusa.neobanco.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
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
    object Historial : Screen("historial")
}

private data class Pestana(val ruta: String, val texto: String, val activo: ImageVector, val inactivo: ImageVector)

private val pestanas = listOf(
    Pestana(Screen.Dashboard.route, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    Pestana(Screen.Tarjetas.route, "Tarjetas", Icons.Filled.CreditCard, Icons.Outlined.CreditCard),
    Pestana(Screen.Metas.route, "Ahorros", Icons.Filled.Savings, Icons.Outlined.Savings),
    Pestana(Screen.Historial.route, "Historial", Icons.Filled.History, Icons.Outlined.History),
    Pestana(Screen.Perfil.route, "Perfil", Icons.Filled.Person, Icons.Outlined.Person),
)

@Composable
fun NeobancoNavHost(
    viewModel: NeobancoViewModel,
    navController: NavHostController = rememberNavController()
) {
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val irA: (String) -> Unit = { ruta ->
        navController.navigate(ruta) {
            if (pestanas.any { it.ruta == ruta }) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                restoreState = true
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                pestanas.forEach { p ->
                    val activa = rutaActual == p.ruta
                    NavigationBarItem(
                        selected = activa,
                        onClick = { irA(p.ruta) },
                        icon = { Icon(if (activa) p.activo else p.inactivo, contentDescription = null) },
                        label = { Text(p.texto) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Morado, selectedTextColor = Morado,
                            unselectedIconColor = Gris, unselectedTextColor = Gris,
                            indicatorColor = Color.White,
                        ),
                    )
                }
            }
        },
    ) { relleno ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(relleno),
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel = viewModel, onNavigate = irA) }
            composable(Screen.Tarjetas.route) { TarjetasScreen(viewModel = viewModel, onNavigate = irA) }
            composable(Screen.Boveda.route) { BovedaScreen(viewModel = viewModel) }
            composable(Screen.Metas.route) { MetasScreen(viewModel = viewModel) }
            composable(Screen.Prestamos.route) { PrestamosScreen(viewModel = viewModel) }
            composable(Screen.Puntos.route) { PuntosScreen(viewModel = viewModel) }
            composable(Screen.Seguros.route) { SegurosScreen() }
            composable(Screen.Perfil.route) { PerfilScreen(viewModel = viewModel) }
            composable(Screen.Historial.route) { HistorialScreen(viewModel = viewModel) }
        }
    }
}
