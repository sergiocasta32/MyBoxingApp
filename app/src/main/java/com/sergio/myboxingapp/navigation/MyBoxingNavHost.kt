package com.sergio.myboxingapp.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.feature.home.HomeScreen
import com.sergio.myboxingapp.feature.settings.SettingsScreen
import com.sergio.myboxingapp.feature.stats.StatsScreen
import com.sergio.myboxingapp.feature.timer.TimerScreen
import kotlinx.serialization.Serializable

// Rutas: cada pantalla es un tipo. Navigation lo convierte en su "dirección" gracias a @Serializable.
@Serializable
data object HomeRoute

@Serializable
data object TimerRoute

@Serializable
data object StatsRoute

@Serializable
data object SettingsRoute

/** Las pestañas de la barra inferior. Durante el timer no se muestra. */
private enum class TopLevelTab(val route: Any, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    HOME(HomeRoute, R.string.tab_home, R.drawable.ic_home),
    STATS(StatsRoute, R.string.tab_stats, R.drawable.ic_bar_chart),
    SETTINGS(SettingsRoute, R.string.tab_settings, R.drawable.ic_settings),
}

@Composable
fun MyBoxingNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = destination?.hasRoute(TimerRoute::class) != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelTab.entries.forEach { tab ->
                        val selected = destination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    // Patrón estándar de pestañas: no apilar pantallas y recordar su estado.
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                HomeScreen(onStartSession = { navController.navigate(TimerRoute) })
            }
            composable<TimerRoute> {
                // popBackStack con ruta: si ya se salió (doble pulsación), no quita también el Home.
                TimerScreen(onExit = { navController.popBackStack<TimerRoute>(inclusive = true) })
            }
            composable<StatsRoute> {
                StatsScreen()
            }
            composable<SettingsRoute> {
                SettingsScreen()
            }
        }
    }
}
