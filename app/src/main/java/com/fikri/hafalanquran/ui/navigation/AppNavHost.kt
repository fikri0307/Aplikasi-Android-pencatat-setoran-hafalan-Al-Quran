package com.fikri.hafalanquran.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fikri.hafalanquran.HafalanQuranApp
import com.fikri.hafalanquran.R
import com.fikri.hafalanquran.ui.screen.beranda.BerandaScreen
import com.fikri.hafalanquran.ui.screen.beranda.BerandaViewModel
import com.fikri.hafalanquran.ui.screen.detailsurah.DetailSurahScreen
import com.fikri.hafalanquran.ui.screen.detailsurah.DetailSurahViewModel
import com.fikri.hafalanquran.ui.screen.formsetoran.FormSetoranScreen
import com.fikri.hafalanquran.ui.screen.formsetoran.FormSetoranViewModel
import com.fikri.hafalanquran.ui.screen.juz.ProgresJuzScreen
import com.fikri.hafalanquran.ui.screen.juz.ProgresJuzViewModel
import com.fikri.hafalanquran.ui.screen.surah.DaftarSurahScreen
import com.fikri.hafalanquran.ui.screen.surah.DaftarSurahViewModel
import com.fikri.hafalanquran.ui.theme.ChipLancarContainer
import com.fikri.hafalanquran.ui.theme.ParchmentDivider

private data class BottomNavTab(
    val route: Route,
    @param:StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(
        route = Route.Beranda,
        labelRes = R.string.nav_beranda,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavTab(
        route = Route.DaftarSurah,
        labelRes = R.string.nav_surah,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    BottomNavTab(
        route = Route.ProgresJuz,
        labelRes = R.string.nav_juz,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView
    )
)

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in bottomNavTabs.map { it.route.route }
    val appContainer = (LocalContext.current.applicationContext as HafalanQuranApp).container

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                HafalanBottomBar(
                    currentDestinationHierarchy = currentDestination?.hierarchy,
                    onTabSelected = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Beranda.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = Route.Beranda.route) {
                val viewModel: BerandaViewModel = viewModel(
                    factory = BerandaViewModel.factory(
                        surahRepository = appContainer.surahRepository,
                        setoranRepository = appContainer.setoranRepository
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                BerandaScreen(
                    uiState = uiState,
                    onTambahSetoran = {
                        navController.navigate(Route.FormSetoran.createRoute())
                    },
                    onSetoranClick = { nomorSurah ->
                        navController.navigate(Route.DetailSurah.createRoute(nomorSurah))
                    },
                    onEditSetoranClick = { setoranId ->
                        navController.navigate(Route.FormSetoran.createRoute(id = setoranId))
                    }
                )
            }

            composable(route = Route.DaftarSurah.route) {
                val viewModel: DaftarSurahViewModel = viewModel(
                    factory = DaftarSurahViewModel.factory(
                        surahRepository = appContainer.surahRepository,
                        setoranRepository = appContainer.setoranRepository
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                DaftarSurahScreen(
                    uiState = uiState,
                    searchQuery = searchQuery,
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onRetry = viewModel::onRetry,
                    onSurahClick = { nomorSurah ->
                        navController.navigate(Route.DetailSurah.createRoute(nomorSurah))
                    }
                )
            }

            composable(
                route = Route.DetailSurah.route,
                arguments = listOf(
                    navArgument(Route.DetailSurah.ARG_NOMOR) {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val nomor = backStackEntry.arguments?.getInt(Route.DetailSurah.ARG_NOMOR) ?: 1
                val viewModel: DetailSurahViewModel = viewModel(
                    factory = DetailSurahViewModel.factory(
                        nomorSurah = nomor,
                        surahRepository = appContainer.surahRepository,
                        setoranRepository = appContainer.setoranRepository
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                DetailSurahScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onTambahSetoran = { nomorSurah ->
                        navController.navigate(Route.FormSetoran.createRoute(nomorSurah = nomorSurah))
                    },
                    onEditSetoran = { setoranId ->
                        navController.navigate(Route.FormSetoran.createRoute(id = setoranId))
                    },
                    onHapusSetoran = viewModel::onHapusSetoran,
                    onRetryAyat = viewModel::onRetryAyat
                )
            }

            composable(
                route = Route.FormSetoran.route,
                arguments = listOf(
                    navArgument(Route.FormSetoran.ARG_NOMOR_SURAH) {
                        type = NavType.IntType
                        defaultValue = -1
                    },
                    navArgument(Route.FormSetoran.ARG_ID) {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val rawNomor = backStackEntry.arguments?.getInt(Route.FormSetoran.ARG_NOMOR_SURAH) ?: -1
                val rawId = backStackEntry.arguments?.getLong(Route.FormSetoran.ARG_ID) ?: -1L
                val nomorSurahAwal = rawNomor.takeIf { it > 0 }
                val setoranId = rawId.takeIf { it > 0L }

                val viewModel: FormSetoranViewModel = viewModel(
                    factory = FormSetoranViewModel.factory(
                        surahRepository = appContainer.surahRepository,
                        setoranRepository = appContainer.setoranRepository,
                        nomorSurahAwal = nomorSurahAwal,
                        setoranId = setoranId
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                FormSetoranScreen(
                    uiState = uiState,
                    onSurahSelected = viewModel::onSurahSelected,
                    onAyatMulaiChange = viewModel::onAyatMulaiChange,
                    onAyatSelesaiChange = viewModel::onAyatSelesaiChange,
                    onTanggalSelected = viewModel::onTanggalSelected,
                    onStatusSelected = viewModel::onStatusSelected,
                    onCatatanChange = viewModel::onCatatanChange,
                    onSimpan = viewModel::onSimpan,
                    onBatal = { navController.popBackStack() },
                    onRetryLoadSurah = viewModel::onRetryLoadSurah
                )
            }

            composable(route = Route.ProgresJuz.route) {
                val viewModel: ProgresJuzViewModel = viewModel(
                    factory = ProgresJuzViewModel.factory(
                        surahRepository = appContainer.surahRepository,
                        setoranRepository = appContainer.setoranRepository
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ProgresJuzScreen(
                    uiState = uiState,
                    onJuzSelected = viewModel::onJuzSelected
                )
            }
        }
    }
}

@Composable
private fun HafalanBottomBar(
    currentDestinationHierarchy: Sequence<androidx.navigation.NavDestination>?,
    onTabSelected: (String) -> Unit
) {
    HorizontalDivider(thickness = 1.dp, color = ParchmentDivider)
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        bottomNavTabs.forEach { tab ->
            val selected = currentDestinationHierarchy?.any { it.route == tab.route.route } == true
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab.route.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = ChipLancarContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
