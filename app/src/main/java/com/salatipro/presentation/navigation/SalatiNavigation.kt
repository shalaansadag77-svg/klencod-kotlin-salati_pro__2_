package com.salatipro.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.adhkar.AdhkarScreen
import com.salatipro.presentation.adhkar.TasbihScreen
import com.salatipro.presentation.home.HomeScreen
import com.salatipro.presentation.more.*
import com.salatipro.presentation.qibla.QiblaScreen
import com.salatipro.presentation.quran.QuranScreen
import com.salatipro.presentation.quran.SurahReaderScreen

private data class BottomNavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun SalatiProApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val banner by viewModel.statusBanner.collectAsState()

    LaunchedEffect(banner) {
        banner?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusBanner()
        }
    }

    val tabs = listOf(
        BottomNavTab("home", "الرئيسية", Icons.Rounded.Home),
        BottomNavTab("quran", "القرآن", Icons.Rounded.MenuBook),
        BottomNavTab("qibla", "القبلة", Icons.Rounded.Explore),
        BottomNavTab("adhkar", "الأذكار", Icons.Rounded.AutoStories),
        BottomNavTab("more", "المزيد", Icons.Rounded.GridView)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(viewModel = viewModel, onNavigate = { navController.navigate(it) })
            }
            composable("quran") {
                QuranScreen(viewModel = viewModel, onOpenSurah = { num -> navController.navigate("surah/$num") })
            }
            composable(
                route = "surah/{surahNumber}",
                arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
            ) { entry ->
                val num = entry.arguments?.getInt("surahNumber") ?: 1
                SurahReaderScreen(surahNumber = num, viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable("qibla") { QiblaScreen(viewModel = viewModel) }
            composable("adhkar") {
                AdhkarScreen(viewModel = viewModel, onOpenTasbih = { navController.navigate("tasbih") })
            }
            composable("tasbih") { TasbihScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("more") { MoreScreen(onNavigate = { navController.navigate(it) }) }
            composable("calendar") { CalendarScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("ramadan") { RamadanScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("asma") { AsmaUlHusnaScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("prayer_log") { PrayerLogScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("adhan_manager") { AdhanManagerScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
            composable("settings") { SettingsScreen(viewModel = viewModel, onBack = { navController.popBackStack() }) }
        }
    }
}
