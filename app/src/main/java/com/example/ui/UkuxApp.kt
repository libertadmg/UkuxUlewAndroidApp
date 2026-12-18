package com.example.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.components.EditorialCircularFab
import com.example.ui.components.UkuxTopBar
import com.example.ui.screens.AgniJournalScreen
import com.example.ui.screens.ApothecaryScreen
import com.example.ui.screens.GlobalSearchScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HydrationAndTimerScreen
import com.example.ui.screens.MenuSettingsScreen
import com.example.ui.screens.PranayamaScreen
import com.example.ui.screens.RhythmCalculatorScreen
import com.example.ui.screens.StateAdvisorScreen
import com.example.ui.theme.UkuxThemeTokens
import com.example.ui.theme.UkuxUlewTheme

object UkuxRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_RHYTHM = "rhythm_calculator"
    const val ROUTE_HYDRATION_TIMER = "hydration_timer"
    const val ROUTE_AGNI_JOURNAL = "agni_journal"
    const val ROUTE_STATE_ADVISOR = "state_advisor"
    const val ROUTE_PRANAYAMA = "pranayama"
    const val ROUTE_APOTHECARY = "apothecary"
    const val ROUTE_SEARCH = "global_search"
    const val ROUTE_MENU = "menu_settings"
}

@Composable
fun UkuxApp(
    viewModel: UkuxViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    var apothecaryInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    UkuxUlewTheme(themeMode = state.preferences.themeMode) {
        val colors = UkuxThemeTokens.colors
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: UkuxRoutes.ROUTE_HOME
        val isHome = currentRoute == UkuxRoutes.ROUTE_HOME

        val sectionTitle = when (currentRoute) {
            UkuxRoutes.ROUTE_RHYTHM -> "Ritmos y ventanas"
            UkuxRoutes.ROUTE_HYDRATION_TIMER -> "Hidratación y boticario"
            UkuxRoutes.ROUTE_AGNI_JOURNAL -> "Bitácora de Agni"
            UkuxRoutes.ROUTE_STATE_ADVISOR -> "Estado actual"
            UkuxRoutes.ROUTE_PRANAYAMA -> "Pausa y respiración"
            UkuxRoutes.ROUTE_APOTHECARY -> "Boticario y glosario"
            UkuxRoutes.ROUTE_SEARCH -> "Búsqueda offline"
            UkuxRoutes.ROUTE_MENU -> "Ajustes y criterio"
            else -> null
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                UkuxTopBar(
                    isHome = isHome,
                    sectionTitle = sectionTitle,
                    onNavigateBack = {
                        if (currentRoute == UkuxRoutes.ROUTE_APOTHECARY && state.selectedApothecaryId != null) {
                            viewModel.selectApothecaryItem(null)
                        } else {
                            navController.popBackStack()
                        }
                    },
                    onOpenSearch = {
                        if (currentRoute != UkuxRoutes.ROUTE_SEARCH) {
                            navController.navigate(UkuxRoutes.ROUTE_SEARCH) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onOpenMenu = {
                        if (currentRoute != UkuxRoutes.ROUTE_MENU) {
                            navController.navigate(UkuxRoutes.ROUTE_MENU) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = colors.accent,
                        contentColor = colors.onAccent,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            floatingActionButton = {
                if (isHome) {
                    EditorialCircularFab(
                        onClick = {
                            navController.navigate(UkuxRoutes.ROUTE_AGNI_JOURNAL) {
                                launchSingleTop = true
                            }
                        },
                        contentDescription = stringResource(R.string.cd_quick_agni_log),
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("home_quick_agni_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = stringResource(R.string.cd_quick_agni_log),
                            tint = colors.onAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = UkuxRoutes.ROUTE_HOME,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(UkuxRoutes.ROUTE_HOME) {
                    HomeScreen(
                        state = state,
                        onOpenRhythm = { navController.navigate(UkuxRoutes.ROUTE_RHYTHM) },
                        onOpenHydrationTimer = {
                            viewModel.clearTimerPreset()
                            navController.navigate(UkuxRoutes.ROUTE_HYDRATION_TIMER)
                        },
                        onOpenAgniJournal = { navController.navigate(UkuxRoutes.ROUTE_AGNI_JOURNAL) },
                        onOpenStateAdvisor = { navController.navigate(UkuxRoutes.ROUTE_STATE_ADVISOR) },
                        onOpenPranayama = {
                            viewModel.setBreathPreset(null)
                            navController.navigate(UkuxRoutes.ROUTE_PRANAYAMA)
                        },
                        onOpenApothecary = {
                            apothecaryInitialTab = 0
                            viewModel.selectApothecaryItem(null)
                            navController.navigate(UkuxRoutes.ROUTE_APOTHECARY)
                        }
                    )
                }

                composable(UkuxRoutes.ROUTE_RHYTHM) {
                    RhythmCalculatorScreen(
                        preferences = state.preferences,
                        onSaveProfile = { wake, activity, season ->
                            viewModel.saveRhythmProfile(wake, activity, season)
                        }
                    )
                }

                composable(UkuxRoutes.ROUTE_HYDRATION_TIMER) {
                    HydrationAndTimerScreen(
                        preferences = state.preferences,
                        todayHydration = state.todayHydration,
                        initialPreset = state.activeTimerPreset,
                        onClearPreset = { viewModel.clearTimerPreset() },
                        onSaveHydration = { weight, climate, activity, total, warm, inf, glasses ->
                            viewModel.saveHydrationState(weight, climate, activity, total, warm, inf, glasses)
                        }
                    )
                }

                composable(UkuxRoutes.ROUTE_AGNI_JOURNAL) {
                    AgniJournalScreen(
                        logs = state.agniLogs,
                        patterns = state.weeklyPatterns,
                        onAddLog = { meal, sensations, sleep, serenity, dinnerHour, notes ->
                            viewModel.addAgniLog(meal, sensations, sleep, serenity, dinnerHour, notes)
                        },
                        onDeleteLog = { id -> viewModel.deleteAgniLog(id) }
                    )
                }

                composable(UkuxRoutes.ROUTE_STATE_ADVISOR) {
                    StateAdvisorScreen(
                        onOpenApothecaryItem = { itemId ->
                            viewModel.selectApothecaryItem(itemId)
                            navController.navigate(UkuxRoutes.ROUTE_APOTHECARY)
                        },
                        onOpenPranayamaWithRhythm = { rhythmId ->
                            viewModel.setBreathPreset(rhythmId)
                            navController.navigate(UkuxRoutes.ROUTE_PRANAYAMA)
                        }
                    )
                }

                composable(UkuxRoutes.ROUTE_PRANAYAMA) {
                    PranayamaScreen(
                        initialRhythmId = state.activeBreathPresetId,
                        hapticsEnabled = state.preferences.hapticsEnabled,
                        onToggleHaptics = { viewModel.setHapticsEnabled(it) }
                    )
                }

                composable(UkuxRoutes.ROUTE_APOTHECARY) {
                    ApothecaryScreen(
                        items = state.apothecaryItems,
                        glossary = state.glossaryEntries,
                        favoriteIds = state.favoriteItemIds,
                        selectedItemId = state.selectedApothecaryId,
                        onSelectItem = { viewModel.selectApothecaryItem(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onLaunchTimer = { plant ->
                            viewModel.prepareTimerFromApothecary(plant)
                            navController.navigate(UkuxRoutes.ROUTE_HYDRATION_TIMER)
                        },
                        initialTab = apothecaryInitialTab
                    )
                }

                composable(UkuxRoutes.ROUTE_SEARCH) {
                    GlobalSearchScreen(
                        state = state,
                        onOpenApothecaryItem = { itemId ->
                            apothecaryInitialTab = 0
                            viewModel.selectApothecaryItem(itemId)
                            navController.navigate(UkuxRoutes.ROUTE_APOTHECARY)
                        },
                        onOpenGlossary = {
                            apothecaryInitialTab = 1
                            viewModel.selectApothecaryItem(null)
                            navController.navigate(UkuxRoutes.ROUTE_APOTHECARY)
                        },
                        onOpenAgniJournal = {
                            navController.navigate(UkuxRoutes.ROUTE_AGNI_JOURNAL)
                        },
                        onOpenToolRoute = { route ->
                            navController.navigate(route)
                        }
                    )
                }

                composable(UkuxRoutes.ROUTE_MENU) {
                    MenuSettingsScreen(
                        state = state,
                        onSelectTheme = { viewModel.setThemeMode(it) },
                        onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                        onGenerateBackupJson = { viewModel.generateBackupJson() },
                        onNotifyStatus = { viewModel.postStatus(it) },
                        onClearAllData = { viewModel.clearAllLocalData() }
                    )
                }
            }
        }
    }
}
