package com.googsu.googsublog.ui

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.googsu.googsublog.BlogViewModel
import com.googsu.googsublog.ui.detail.DetailScreen
import com.googsu.googsublog.ui.favorite.FavoriteScreen
import com.googsu.googsublog.ui.home.HomeScreen
import com.googsu.googsublog.ui.search.SearchScreen
import com.googsu.googsublog.ui.settings.SettingsScreen

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val bottomTabs = listOf(
    BottomTab("home", "Home", Icons.Filled.Home),
    BottomTab("search", "Search", Icons.Filled.Search),
    BottomTab("favorites", "Favorites", Icons.Filled.Bookmark),
    BottomTab("settings", "Settings", Icons.Filled.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogsuBlogApp(
    viewModel: BlogViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val isDetail = currentRoute.startsWith("detail/")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Googsu Blog") },
                navigationIcon = {
                    if (isDetail) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기")
                        }
                    }
                },
                actions = {
                    if (!isDetail) {
                        IconButton(onClick = viewModel::refresh) {
                            Icon(Icons.Filled.Refresh, contentDescription = "피드 새로고침")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!isDetail) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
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
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") {
                HomeScreen(
                    uiState = uiState,
                    onRefresh = viewModel::refresh,
                    onRetry = viewModel::refresh,
                    onPostClick = { post -> navController.navigate("detail/${Uri.encode(post.link)}") },
                    onFavoriteClick = viewModel::toggleFavorite
                )
            }
            composable("search") {
                SearchScreen(
                    posts = uiState.posts,
                    favoriteLinks = uiState.favoriteLinks,
                    onPostClick = { post -> navController.navigate("detail/${Uri.encode(post.link)}") },
                    onFavoriteClick = viewModel::toggleFavorite
                )
            }
            composable("favorites") {
                FavoriteScreen(
                    favorites = uiState.favorites,
                    favoriteLinks = uiState.favoriteLinks,
                    onPostClick = { post -> navController.navigate("detail/${Uri.encode(post.link)}") },
                    onFavoriteClick = viewModel::toggleFavorite
                )
            }
            composable("settings") {
                SettingsScreen(onRefresh = viewModel::refresh)
            }
            composable("detail/{link}") { entry ->
                val link = entry.arguments?.getString("link").orEmpty()
                val post = (uiState.posts + uiState.favorites).firstOrNull { it.link == link }
                DetailScreen(
                    post = post,
                    isFavorite = post?.let { uiState.favoriteLinks.contains(it.link) } == true,
                    onFavoriteClick = { post?.let(viewModel::toggleFavorite) }
                )
            }
        }
    }
}
