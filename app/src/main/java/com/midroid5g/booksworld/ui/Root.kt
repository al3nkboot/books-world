package com.midroid5g.booksworld.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.screens.AchievementsScreen
import com.midroid5g.booksworld.ui.screens.ExperienceScreen
import com.midroid5g.booksworld.ui.screens.HomeScreen
import com.midroid5g.booksworld.ui.screens.LibraryScreen
import com.midroid5g.booksworld.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val EXPERIENCE = "experience"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"
}

private data class Tab(
    val route: String,
    val label: Int,
    val icon: ImageVector,
)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.nav_home, Icons.Filled.Home),
    Tab(Routes.LIBRARY, R.string.nav_library, Icons.AutoMirrored.Outlined.MenuBook),
    Tab(Routes.EXPERIENCE, R.string.nav_experience, Icons.Outlined.FormatQuote),
    Tab(Routes.ACHIEVEMENTS, R.string.nav_achievements, Icons.Outlined.CalendarMonth),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksWorldRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTab = tabs.any { it.route == currentRoute }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val messageRes by viewModel.message.collectAsState()

    val messageText = messageRes?.let { stringResource(it) }
    remember(messageText) {
        if (messageText != null) {
            scope.launch { snackbar.showSnackbar(messageText) }
            viewModel.clearMessage()
        }
        messageText
    }

    val titleRes = when (currentRoute) {
        Routes.LIBRARY -> R.string.nav_library
        Routes.EXPERIENCE -> R.string.nav_experience
        Routes.ACHIEVEMENTS -> R.string.nav_achievements
        Routes.SETTINGS -> R.string.action_settings
        else -> R.string.nav_home
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(titleRes)) },
                navigationIcon = {
                    if (!isTab) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                actions = {
                    if (isTab) {
                        IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.action_settings),
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (isTab) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) { HomeScreen(viewModel) }
            composable(Routes.LIBRARY) { LibraryScreen(viewModel) }
            composable(Routes.EXPERIENCE) { ExperienceScreen(viewModel) }
            composable(Routes.ACHIEVEMENTS) { AchievementsScreen(viewModel) }
            composable(Routes.SETTINGS) { SettingsScreen(viewModel) }
        }
    }
}
