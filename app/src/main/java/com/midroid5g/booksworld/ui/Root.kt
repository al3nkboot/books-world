package com.midroid5g.booksworld.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.ui.screens.AboutScreen
import com.midroid5g.booksworld.ui.screens.AchievementsScreen
import com.midroid5g.booksworld.ui.screens.BookDetailScreen
import com.midroid5g.booksworld.ui.screens.BookEditScreen
import com.midroid5g.booksworld.ui.screens.ExperienceScreen
import com.midroid5g.booksworld.ui.screens.FreeBooksScreen
import com.midroid5g.booksworld.ui.screens.ReaderScreen
import com.midroid5g.booksworld.ui.screens.HomeScreen
import com.midroid5g.booksworld.ui.screens.LibraryScreen
import com.midroid5g.booksworld.ui.screens.QuotesScreen
import com.midroid5g.booksworld.ui.screens.RatingScreen
import com.midroid5g.booksworld.ui.screens.SettingsScreen
import com.midroid5g.booksworld.ui.screens.YearRecapScreen

object Routes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val EXPERIENCE = "experience"
    const val ACHIEVEMENTS = "achievements"
    const val SETTINGS = "settings"
    const val BOOKS = "book/{bookId}"
    const val BOOK_EDIT = "bookEdit?bookId={bookId}"
    const val QUOTES = "quotes"
    const val RATING = "rating/{bookId}"
    const val ABOUT = "about"
    const val YEAR_RECAP = "yearRecap"
    const val FREE_BOOKS = "freeBooks"
    const val FREE_READER = "freeReader/{index}"

    fun freeReader(index: Int): String = "freeReader/$index"

    fun book(bookId: Long): String = "book/$bookId"
    fun edit(bookId: Long?): String = "bookEdit?bookId=${bookId ?: 0L}"
    fun rating(bookId: Long): String = "rating/$bookId"
}

private data class Tab(
    val route: String,
    val label: Int,
    val icon: @Composable () -> Unit,
)

private val tabs = listOf(
    Tab(Routes.HOME, R.string.nav_home) { Icon(Icons.Filled.Home, contentDescription = null) },
    Tab(Routes.LIBRARY, R.string.nav_library) {
        Icon(painterResource(R.drawable.ic_menu_book), contentDescription = null)
    },
    Tab(Routes.EXPERIENCE, R.string.nav_experience) {
        Icon(painterResource(R.drawable.ic_format_quote), contentDescription = null)
    },
    Tab(Routes.ACHIEVEMENTS, R.string.nav_achievements) {
        Icon(painterResource(R.drawable.ic_calendar_month), contentDescription = null)
    },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksWorldRoot(viewModel: AppViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
    val isTab = tabs.any { it.route == currentRoute }
    val snackbar = remember { SnackbarHostState() }
    val uiMessage by viewModel.message.collectAsState()

    LaunchedEffect(uiMessage) {
        val message = uiMessage
        if (message != null) {
            val result = snackbar.showSnackbar(
                message = message.text,
                actionLabel = message.actionLabel,
                duration = if (message.actionLabel != null) {
                    SnackbarDuration.Long
                } else {
                    SnackbarDuration.Short
                },
            )
            if (result == SnackbarResult.ActionPerformed) {
                message.onAction?.invoke()
            }
            viewModel.clearMessage(message.id)
        }
    }

    val editingBookId = backStackEntry?.arguments?.getLong("bookId") ?: 0L
    val titleRes = when {
        currentRoute == Routes.LIBRARY -> R.string.nav_library
        currentRoute == Routes.EXPERIENCE -> R.string.nav_experience
        currentRoute == Routes.ACHIEVEMENTS -> R.string.nav_achievements
        currentRoute == Routes.SETTINGS -> R.string.action_settings
        currentRoute?.startsWith("bookEdit") == true ->
            if (editingBookId > 0L) R.string.book_edit_title else R.string.book_add_title
        currentRoute?.startsWith("book/") == true -> R.string.book_details
        currentRoute == Routes.QUOTES -> R.string.quotes_title
        currentRoute?.startsWith("rating/") == true -> R.string.rating_title
        currentRoute == Routes.ABOUT -> R.string.settings_about
        currentRoute == Routes.YEAR_RECAP -> R.string.year_recap_title
        currentRoute == Routes.FREE_BOOKS -> R.string.free_books_title
        currentRoute?.startsWith("freeReader/") == true -> R.string.reader_title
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
                            icon = tab.icon,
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
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenLibrary = {
                        navController.navigate(Routes.LIBRARY) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    viewModel = viewModel,
                    onAddBook = { navController.navigate(Routes.edit(null)) },
                    onOpenBook = { navController.navigate(Routes.book(it)) },
                    onOpenFreeBooks = { navController.navigate(Routes.FREE_BOOKS) },
                )
            }
            composable(Routes.FREE_BOOKS) {
                FreeBooksScreen(
                    viewModel = viewModel,
                    onRead = { book ->
                        val index = com.midroid5g.booksworld.data.FreeBookCatalog.books.indexOf(book)
                        if (index >= 0) navController.navigate(Routes.freeReader(index))
                    },
                )
            }
            composable(
                route = Routes.FREE_READER,
                arguments = listOf(navArgument("index") { type = NavType.IntType }),
            ) { entry ->
                val book = com.midroid5g.booksworld.data.FreeBookCatalog.books
                    .getOrNull(entry.arguments?.getInt("index") ?: -1)
                if (book != null) ReaderScreen(viewModel, book)
            }
            composable(Routes.EXPERIENCE) {
                ExperienceScreen(
                    viewModel = viewModel,
                    onOpenBook = { navController.navigate(Routes.rating(it)) },
                    onOpenQuotes = { navController.navigate(Routes.QUOTES) },
                )
            }
            composable(Routes.ACHIEVEMENTS) {
                AchievementsScreen(
                    viewModel = viewModel,
                    onOpenYearRecap = { navController.navigate(Routes.YEAR_RECAP) },
                )
            }
            composable(Routes.YEAR_RECAP) { YearRecapScreen(viewModel) }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.ABOUT) { AboutScreen() }
            composable(Routes.QUOTES) { QuotesScreen(viewModel) }
            composable(
                route = Routes.RATING,
                arguments = listOf(navArgument("bookId") { type = NavType.LongType }),
            ) { entry ->
                RatingScreen(
                    viewModel = viewModel,
                    bookId = entry.arguments?.getLong("bookId") ?: 0L,
                )
            }
            composable(
                route = Routes.BOOKS,
                arguments = listOf(navArgument("bookId") { type = NavType.LongType }),
            ) { entry ->
                val bookId = entry.arguments?.getLong("bookId") ?: 0L
                BookDetailScreen(
                    viewModel = viewModel,
                    bookId = bookId,
                    onEdit = { navController.navigate(Routes.edit(bookId)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.BOOK_EDIT,
                arguments = listOf(
                    navArgument("bookId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) { entry ->
                val bookId = entry.arguments?.getLong("bookId")?.takeIf { it > 0L }
                BookEditScreen(
                    viewModel = viewModel,
                    bookId = bookId,
                    onDone = { navController.popBackStack() },
                )
            }
        }
    }
}
