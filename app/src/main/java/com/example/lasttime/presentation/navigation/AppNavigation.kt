package com.example.lasttime.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lasttime.presentation.AppViewModelProvider
import com.example.lasttime.presentation.calendar.CalendarScreen
import com.example.lasttime.presentation.components.AddActivityDialog
import com.example.lasttime.presentation.components.MemineBottomBar
import com.example.lasttime.presentation.components.MemineTab
import com.example.lasttime.presentation.history.HistoryScreen
import com.example.lasttime.presentation.home.HomeScreen
import com.example.lasttime.presentation.home.HomeViewModel
import com.example.lasttime.ui.theme.AppBackground
import java.time.LocalDate

/**
 * 🐥 O Guarda de Trânsito das Telas (AppNavigation)!
 * Este guarda diz qual tela deve aparecer quando você clica nas abas de baixo (Home, Calendário, Histórico)
 * ou quando você clica no botão "+" para abrir o formulário flutuante!
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    homeViewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val navController = rememberNavController()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    // Pega as categorias cadastradas diretamente da HomeViewModel
    val categories by homeViewModel.categories.collectAsStateWithLifecycle()
    val availableCategories = categories.ifEmpty { listOf("Trabalho", "Pessoal", "Plantas") }

    // Controla se o formulário flutuante de criar tarefa está aberto
    var showAddDialog by remember { mutableStateOf(false) }

    // Se o usuário clicou em uma data no calendário, guarda ela aqui para colocar no formulário!
    var selectedCalendarDate by remember { mutableStateOf<LocalDate?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Mostra as mensagens flutuantes na tela (ex: "Atividade salva com sucesso.")
    LaunchedEffect(Unit) {
        homeViewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    val currentTab = when (route) {
        Routes.CALENDAR -> MemineTab.CALENDARIO
        else -> MemineTab.ATIVIDADES
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground),
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
            // A barra inferior com os botões das abas
            MemineBottomBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    when (tab) {
                        MemineTab.ATIVIDADES -> navController.navigateToTab(Routes.HOME)
                        MemineTab.CALENDARIO -> navController.navigateToTab(Routes.CALENDAR)
                    }
                },
                onAddClick = {
                    selectedCalendarDate = null
                    showAddDialog = true
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = AppBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // As estradas (rotas) que levam a cada tela
            NavHost(
                navController = navController,
                startDestination = Routes.HOME,
                modifier = Modifier.fillMaxSize()
            ) {
                // 1. A estrada que leva para a Tela Inicial (Home)
                composable(Routes.HOME) {
                    HomeScreen(
                        viewModel = homeViewModel,
                        onActivityClick = { id ->
                            navController.navigate(Routes.historyOf(id)) { launchSingleTop = true }
                        }
                    )
                }

                // 2. A estrada que leva para a Tela do Calendário
                composable(Routes.CALENDAR) {
                    CalendarScreen(
                        onAddActivityForDate = { date ->
                            selectedCalendarDate = date
                            showAddDialog = true
                        }
                    )
                }

                // 3. A estrada que leva para a Tela de Histórico & Kanban
                composable(Routes.HISTORY) {
                    HistoryScreen(
                        onBackClick = if (navController.previousBackStackEntry != null) {
                            { navController.popBackStack() }
                        } else null
                    )
                }

                // 4. A estrada que leva para o Histórico de uma atividade específica
                composable(
                    route = Routes.HISTORY_DETAIL,
                    arguments = listOf(navArgument(Routes.ARG_ACTIVITY_ID) { type = NavType.LongType })
                ) {
                    HistoryScreen(
                        onBackClick = { navController.popBackStack() }
                    )
                }
            }

            // ➕ O formulário flutuante que aparece quando você clica em criar tarefa
            if (showAddDialog) {
                AddActivityDialog(
                    onDismiss = {
                        showAddDialog = false
                        selectedCalendarDate = null
                    },
                    availableCategories = availableCategories,
                    initialDate = selectedCalendarDate,
                    onAddCategory = { newCategory ->
                        homeViewModel.addCategory(newCategory)
                    },
                    onSave = { name, date, category, notes ->
                        homeViewModel.addActivity(name, date, category, notes)
                        showAddDialog = false
                        selectedCalendarDate = null
                    }
                )
            }
        }
    }
}

/** Função utilitária para trocar de aba suavemente */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
