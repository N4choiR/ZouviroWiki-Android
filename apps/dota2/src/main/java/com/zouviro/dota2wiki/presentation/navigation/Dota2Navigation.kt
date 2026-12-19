package com.zouviro.dota2wiki.presentation.navigation

import androidx.activity.compose.BackHandler

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zouviro.core.database.preferences.FavoritesPreferencesRepository
import com.zouviro.dota2wiki.presentation.explore.Dota2ExploreViewModel
import com.zouviro.dota2wiki.presentation.explore.ExploreScreen
import com.zouviro.dota2wiki.presentation.favorites.Dota2FavoritesViewModel
import com.zouviro.dota2wiki.presentation.favorites.FavoritesScreen
import com.zouviro.dota2wiki.presentation.home.Dota2ViewModel
import com.zouviro.dota2wiki.presentation.home.HomeScreen
import com.zouviro.dota2wiki.presentation.settings.SettingsScreen
import com.zouviro.games.dota2.content.Dota2ContentRepository
import kotlinx.coroutines.launch

private data class DotaDestination(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinations = listOf(
    DotaDestination("home", "Home", Icons.Filled.Home),
    DotaDestination("explore", "Explore", Icons.Filled.Search),
    DotaDestination("favorites", "Favorites", Icons.Filled.Favorite),
    DotaDestination("settings", "Settings", Icons.Filled.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dota2Navigation(
    themeMode: String,
    accentColor: Int,
    onThemeModeChange: (String) -> Unit,
    onAccentColorChange: (Int) -> Unit,
    language: String,
    onLanguageChange: (String) -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    val contentRepository = remember(context) {
        Dota2ContentRepository(context.applicationContext)
    }

    val favoritesRepository = remember(context) {
        FavoritesPreferencesRepository(context.applicationContext)
    }

    val favoriteIds by favoritesRepository.favoriteIds.collectAsState(
        initial = emptySet()
    )

    val homeViewModel: Dota2ViewModel = viewModel(
        factory = remember(contentRepository) {
            Dota2ViewModel.factory(contentRepository)
        }
    )

    val exploreViewModel: Dota2ExploreViewModel = viewModel(
        factory = remember(contentRepository) {
            Dota2ExploreViewModel.factory(contentRepository)
        }
    )

    val favoritesViewModel: Dota2FavoritesViewModel = viewModel(
        factory = remember(favoritesRepository, contentRepository) {
            Dota2FavoritesViewModel.factory(
                favoritesRepository,
                contentRepository
            )
        }
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val exploreState by exploreViewModel.uiState.collectAsState()

    val onExploreDetailBack: () -> Unit = {
        val state = exploreViewModel.uiState.value
        val returnToPreviousScreen =
            state.openedFromHome || state.openedFromFavorites

        exploreViewModel.clearItemSelection()

        if (returnToPreviousScreen) {
            navController.popBackStack()
        }
    }

    BackHandler(enabled = currentDestination?.route != "home") {
        when {
            currentDestination?.route == "explore" && exploreState.selectedItem != null -> {
                onExploreDetailBack()
            }

            currentDestination?.route == "explore" && exploreState.selectedCategory != null -> {
                exploreViewModel.clearSelection()
            }

            else -> {
                navController.navigate("home") {
                    popUpTo(navController.graph.startDestinationId) {
                        saveState = false
                    }
                    launchSingleTop = true
                    restoreState = false
                }
            }
        }
    }

    fun navigateToDrawerRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
        coroutineScope.launch { drawerState.close() }
    }

    fun openDrawerCategory(categoryId: String) {
        exploreViewModel.selectCategory(categoryId)
        navigateToDrawerRoute("explore")
    }

    val selectedIndex = destinations.indexOfFirst { destination ->
        currentDestination?.hierarchy?.any {
            it.route == destination.route
        } == true
    }.coerceAtLeast(0)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        if (language == "fa") "زوویرو ویکی" else "ZouviroWiki",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        if (language == "fa") "دوتا ۲" else "DOTA 2",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "خانه" else "Home") },
                    selected = currentDestination?.route == "home",
                    onClick = { navigateToDrawerRoute("home") }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "کاوش" else "Explore") },
                    selected = currentDestination?.route == "explore" &&
                        exploreState.selectedCategory == null,
                    onClick = {
                        exploreViewModel.clearSelection()
                        navigateToDrawerRoute("explore")
                    }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "قهرمانان" else "Heroes") },
                    selected = currentDestination?.route == "explore" &&
                        exploreState.selectedCategory == "heroes",
                    onClick = { openDrawerCategory("heroes") }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "توانایی‌ها" else "Abilities") },
                    selected = currentDestination?.route == "explore" &&
                        exploreState.selectedCategory == "abilities",
                    onClick = { openDrawerCategory("abilities") }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "آیتم‌ها" else "Items") },
                    selected = currentDestination?.route == "explore" &&
                        exploreState.selectedCategory == "items",
                    onClick = { openDrawerCategory("items") }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "راهنماها" else "Guides") },
                    selected = currentDestination?.route == "explore" &&
                        exploreState.selectedCategory == "guides",
                    onClick = { openDrawerCategory("guides") }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "علاقه‌مندی‌ها" else "Favorites") },
                    selected = currentDestination?.route == "favorites",
                    onClick = {
                        exploreViewModel.clearSelection()
                        navigateToDrawerRoute("favorites")
                    }
                )

                NavigationDrawerItem(
                    label = { Text(if (language == "fa") "تنظیمات" else "Settings") },
                    selected = currentDestination?.route == "settings",
                    onClick = { navigateToDrawerRoute("settings") }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = { Text(if (language == "fa") "زوویرو ویکی" else "ZouviroWiki") },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                coroutineScope.launch { drawerState.open() }
                            }
                        ) {
                            Icon(
                                Icons.Filled.Menu,
                                contentDescription = if (language == "fa") "باز کردن منو" else "Open menu"
                            )
                        }
                    }
                )
            },
        bottomBar = {
            DotaBottomNavigation(
                selectedIndex = selectedIndex,
                language = language,
                onItemSelected = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = false
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = homeViewModel,
                    language = language,
                    onCategoryClick = { category ->
                        homeViewModel.selectCategory(category)
                    },
                    onItemClick = { item ->
                        exploreViewModel.openItem(item, fromHome = true)
                        navController.navigate("explore")
                    }
                )
            }

            composable("explore") {
                ExploreScreen(
                    viewModel = exploreViewModel,
                    language = language,
                    favoriteIds = favoriteIds,
                    onDetailBack = onExploreDetailBack,

                    onFavoriteToggle = { id ->
                        coroutineScope.launch {
                            val currentState = exploreViewModel.uiState.value
                            val isRemovingFavorite = id in favoriteIds

                            favoritesRepository.toggleFavorite(id)

                            if (
                                isRemovingFavorite &&
                                currentState.openedFromFavorites &&
                                currentState.selectedItem?.id == id
                            ) {
                                exploreViewModel.clearSelection()

                                navController.navigate("favorites") {
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }

            composable("favorites") {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    language = language,
                    onItemClick = { item ->
                        exploreViewModel.openItem(item, fromFavorites = true)
                        navController.navigate("explore")
                    }
                )
            }

            composable("settings") {
                SettingsScreen(
                    themeMode = themeMode,
                    accentColor = accentColor,
                    onThemeModeChange = onThemeModeChange,
                    onAccentColorChange = onAccentColorChange,
                    language = language,
                    onLanguageChange = onLanguageChange
                )
            }
        }
        }
    }
}

@Composable
private fun DotaBottomNavigation(
    selectedIndex: Int,
    language: String,
    onItemSelected: (DotaDestination) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val itemWidth = maxWidth / destinations.size

        val indicatorOffset by animateDpAsState(
            targetValue = itemWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "Dota navigation indicator"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(itemWidth)
                .height(54.dp)
                .padding(horizontal = 5.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primary)
                .align(Alignment.CenterStart)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            destinations.forEachIndexed { index, destination ->
                val selected = selectedIndex == index

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember {
                                MutableInteractionSource()
                            },
                            indication = null
                        ) {
                            onItemSelected(destination)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        val iconTint = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            tint = iconTint
                        )

                        Text(
                            text = if (language == "fa") when (destination.route) {
                                "home" -> "خانه"
                                "explore" -> "کاوش"
                                "favorites" -> "علاقه‌مندی‌ها"
                                "settings" -> "تنظیمات"
                                else -> destination.label
                            } else destination.label,
                            fontSize = 10.sp,
                            color = iconTint,
                            fontWeight = if (selected) {
                                androidx.compose.ui.text.font.FontWeight.Bold
                            } else {
                                androidx.compose.ui.text.font.FontWeight.Normal
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DotaPlaceholderScreen(title: String) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = title)
    }
}




