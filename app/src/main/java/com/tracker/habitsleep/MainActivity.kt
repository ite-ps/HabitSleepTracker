package com.tracker.habitsleep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tracker.habitsleep.data.AppThemeMode
import com.tracker.habitsleep.data.BackgroundType
import com.tracker.habitsleep.data.CustomizationState
import com.tracker.habitsleep.data.ThemePreferences
import com.tracker.habitsleep.ui.ViewModelFactory
import com.tracker.habitsleep.ui.components.AppBackground
import com.tracker.habitsleep.ui.components.CustomizationDialog
import com.tracker.habitsleep.ui.navigation.Screen
import com.tracker.habitsleep.ui.screens.habits.HabitsScreen
import com.tracker.habitsleep.ui.screens.habits.HabitsViewModel
import com.tracker.habitsleep.ui.screens.sleep.SleepScreen
import com.tracker.habitsleep.ui.screens.sleep.SleepViewModel
import com.tracker.habitsleep.ui.screens.stats.StatsScreen
import com.tracker.habitsleep.ui.screens.stats.StatsViewModel
import com.tracker.habitsleep.ui.theme.HabitSleepTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as HabitSleepApp
        val viewModelFactory = ViewModelFactory(app.habitRepository, app.sleepRepository)

        setContent {
            val customizationState by app.themePreferences.customizationState.collectAsState()

            HabitSleepTrackerTheme(customizationState = customizationState) {
                AppBackground(customizationState = customizationState) {
                    MainScreen(
                        viewModelFactory = viewModelFactory,
                        themePreferences = app.themePreferences,
                        customizationState = customizationState
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModelFactory: ViewModelFactory,
    themePreferences: ThemePreferences,
    customizationState: CustomizationState
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val habitsViewModel: HabitsViewModel = viewModel(factory = viewModelFactory)
    val sleepViewModel: SleepViewModel = viewModel(factory = viewModelFactory)
    val statsViewModel: StatsViewModel = viewModel(factory = viewModelFactory)

    var showCustomizationDialog by remember { mutableStateOf(false) }
    var quickThemeMenuExpanded by remember { mutableStateOf(false) }

    val hasCustomBg = customizationState.backgroundType != BackgroundType.NONE

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = if (hasCustomBg) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = when (currentRoute) {
                                Screen.Habits.route -> "Трекер Привычек"
                                Screen.Sleep.route -> "Трекер Сна"
                                Screen.Stats.route -> "Аналитика и Прогресс"
                                else -> "Привычки и Сон"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    // Customization Palette Button (Dynamic color, custom colors, backgrounds)
                    IconButton(onClick = { showCustomizationDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Оформление и фон",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Quick Theme Mode Switcher
                    Box {
                        IconButton(onClick = { quickThemeMenuExpanded = true }) {
                            Icon(
                                imageVector = when (customizationState.themeMode) {
                                    AppThemeMode.DARK -> Icons.Default.DarkMode
                                    AppThemeMode.LIGHT -> Icons.Default.LightMode
                                    AppThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
                                },
                                contentDescription = "Выбор темы оформления"
                            )
                        }

                        DropdownMenu(
                            expanded = quickThemeMenuExpanded,
                            onDismissRequest = { quickThemeMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("🌙 Тёмная тема") },
                                onClick = {
                                    themePreferences.setThemeMode(AppThemeMode.DARK)
                                    quickThemeMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("☀️ Светлая тема") },
                                onClick = {
                                    themePreferences.setThemeMode(AppThemeMode.LIGHT)
                                    quickThemeMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("⚙️ Как в системе") },
                                onClick = {
                                    themePreferences.setThemeMode(AppThemeMode.SYSTEM)
                                    quickThemeMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("🎨 Все настройки оформления…") },
                                onClick = {
                                    quickThemeMenuExpanded = false
                                    showCustomizationDialog = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (hasCustomBg) {
                        Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.background
                    }
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = if (hasCustomBg) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Habits.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Habits.route) {
                HabitsScreen(viewModel = habitsViewModel)
            }
            composable(Screen.Sleep.route) {
                SleepScreen(viewModel = sleepViewModel)
            }
            composable(Screen.Stats.route) {
                StatsScreen(viewModel = statsViewModel)
            }
        }

        if (showCustomizationDialog) {
            CustomizationDialog(
                customizationState = customizationState,
                themePreferences = themePreferences,
                onDismissRequest = { showCustomizationDialog = false }
            )
        }
    }
}
