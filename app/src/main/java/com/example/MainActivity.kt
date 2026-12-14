package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.CartoonLibraryScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkoutSessionScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.TreinoToonTheme
import com.example.ui.viewmodel.TreinoViewModel

private data class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private object Routes {
    const val WORKOUTS = "workouts"
    const val CARTOONS = "cartoons"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val SESSION = "session/{routineId}"
    fun session(routineId: Long) = "session/$routineId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TreinoViewModel = viewModel(factory = TreinoViewModel.Factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            TreinoToonTheme(darkTheme = prefs.darkTheme) {
                TreinoToonApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun TreinoToonApp(viewModel: TreinoViewModel) {
    val navController = rememberNavController()
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    val exercises by viewModel.exercises.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val tabs = remember {
        listOf(
            TopTab(Routes.WORKOUTS, R.string.nav_workouts, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workouts"),
            TopTab(Routes.CARTOONS, R.string.nav_exercises, Icons.Filled.PlayCircleFilled, Icons.Outlined.PlayCircleOutline, "tab_cartoons"),
            TopTab(Routes.PROGRESS, R.string.nav_progress, Icons.Filled.BarChart, Icons.Outlined.BarChart, "tab_progress"),
            TopTab(Routes.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "tab_settings"),
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isSessionRoute = currentDestination?.route?.startsWith("session/") == true

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp && !isSessionRoute

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !isSessionRoute) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.tertiary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.tertiary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.WORKOUTS,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.WORKOUTS) {
                        WorkoutsScreen(
                            routines = routines,
                            exercises = exercises,
                            totalWorkoutsCompleted = progressState.totalWorkouts,
                            onStartWorkout = { routineId ->
                                navController.navigate(Routes.session(routineId))
                            },
                            onCreateRoutine = viewModel::createRoutine,
                            onDeleteRoutine = viewModel::deleteRoutine,
                            onNavigateToSyncSettings = {
                                navController.navigate(Routes.SETTINGS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }

                    composable(Routes.CARTOONS) {
                        CartoonLibraryScreen(exercises = exercises)
                    }

                    composable(Routes.PROGRESS) {
                        ProgressScreen(
                            state = progressState,
                            onSelectExercise = viewModel::selectProgressExercise,
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            preferences = preferences,
                            routines = routines,
                            onToggleDarkTheme = viewModel::setDarkTheme,
                            onUpdateReminder = viewModel::updateReminderSettings,
                            onSendTestNotification = viewModel::sendTestNotificationNow,
                            onGenerateBackupJson = viewModel::generateBackupJson,
                            onImportBackupJson = viewModel::importBackupJson,
                        )
                    }

                    composable(
                        route = Routes.SESSION,
                        arguments = listOf(navArgument("routineId") { type = NavType.LongType }),
                    ) { backStackEntry ->
                        val routineId = backStackEntry.arguments?.getLong("routineId") ?: 1L
                        val routineFlow = remember(routineId) { viewModel.observeRoutine(routineId) }
                        val routineWithItems by routineFlow.collectAsStateWithLifecycle()

                        WorkoutSessionScreen(
                            routineWithItems = routineWithItems,
                            allExercises = exercises,
                            onBack = { navController.popBackStack() },
                            onAddExerciseToRoutine = viewModel::addExerciseToRoutine,
                            onFinishWorkout = { id, name, duration, entries, notes ->
                                viewModel.completeWorkoutSession(id, name, duration, entries, notes)
                                navController.popBackStack()
                            },
                        )
                    }
                }
            }
        }
    }
}
