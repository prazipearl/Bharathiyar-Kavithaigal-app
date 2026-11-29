package com.bulkpe.bharathi.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bulkpe.bharathi.presentation.screens.browse.BrowseScreen
import com.bulkpe.bharathi.presentation.screens.browse.CategoryPoemsScreen
import com.bulkpe.bharathi.presentation.screens.favorites.FavoritesScreen
import com.bulkpe.bharathi.presentation.screens.home.HomeScreen
import com.bulkpe.bharathi.presentation.screens.poemdetail.PoemDetailScreen
import com.bulkpe.bharathi.presentation.screens.search.SearchScreen
import com.bulkpe.bharathi.presentation.screens.settings.SettingsScreen
import com.bulkpe.bharathi.presentation.screens.notifications.NotificationScreen
import com.bulkpe.bharathi.presentation.screens.splash.SplashScreen
import com.bulkpe.bharathi.presentation.screens.streak.ReadingStreakScreen
import com.bulkpe.bharathi.ui.language.LocalAppLanguage
import com.bulkpe.bharathi.ui.language.AppLanguage
import com.bulkpe.bharathi.ui.theme.AntiqueGold
import com.bulkpe.bharathi.ui.theme.RusticMaroon

@Composable
fun BharathiNavHost() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Browse,
        BottomNavItem.Favorites
    )

    val showBottomBar = currentDestination?.route in bottomNavItems.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.englishLabel
                                )
                            },
                            label = {
                                val label = if (LocalAppLanguage.current == AppLanguage.TAMIL)
                                    item.tamilLabel else item.englishLabel
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = RusticMaroon,
                                selectedTextColor = RusticMaroon,
                                unselectedIconColor = RusticMaroon.copy(alpha = 0.5f),
                                unselectedTextColor = RusticMaroon.copy(alpha = 0.5f),
                                indicatorColor = AntiqueGold.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoutes.SPLASH,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(300)) }
        ) {
            composable(NavRoutes.SPLASH) {
                SplashScreen(
                    onNavigateToHome = {
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(NavRoutes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.HOME) {
                HomeScreen(
                    onPoemClick = { poemId ->
                        navController.navigate(NavRoutes.poemDetail(poemId))
                    },
                    onSearchClick = {
                        navController.navigate(NavRoutes.SEARCH)
                    },
                    onSettingsClick = {
                        navController.navigate(NavRoutes.SETTINGS)
                    },
                    onStreakClick = {
                        navController.navigate(NavRoutes.READING_STREAK)
                    },
                    onNotificationsClick = {
                        navController.navigate(NavRoutes.NOTIFICATIONS)
                    }
                )
            }

            composable(NavRoutes.BROWSE) {
                BrowseScreen(
                    onCategoryClick = { categoryId ->
                        navController.navigate(NavRoutes.categoryPoems(categoryId))
                    }
                )
            }

            composable(NavRoutes.FAVORITES) {
                FavoritesScreen(
                    onPoemClick = { poemId ->
                        navController.navigate(NavRoutes.poemDetail(poemId))
                    }
                )
            }

            composable(
                route = NavRoutes.CATEGORY_POEMS,
                arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
            ) { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                CategoryPoemsScreen(
                    categoryId = categoryId,
                    onPoemClick = { poemId ->
                        navController.navigate(NavRoutes.poemDetail(poemId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.POEM_DETAIL,
                arguments = listOf(navArgument("poemId") { type = NavType.IntType })
            ) { backStackEntry ->
                val poemId = backStackEntry.arguments?.getInt("poemId") ?: 1
                PoemDetailScreen(
                    poemId = poemId,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.SEARCH) {
                SearchScreen(
                    onPoemClick = { poemId ->
                        navController.navigate(NavRoutes.poemDetail(poemId))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.SETTINGS) {
                SettingsScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.READING_STREAK) {
                ReadingStreakScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.NOTIFICATIONS) {
                NotificationScreen(
                    onBack = { navController.popBackStack() },
                    onPoemClick = { poemId ->
                        navController.navigate(NavRoutes.poemDetail(poemId))
                    }
                )
            }
        }
    }
}
