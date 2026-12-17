package com.zouviro.dota2wiki.presentation.navigation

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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.zouviro.dota2wiki.presentation.home.Dota2ViewModel
import com.zouviro.dota2wiki.presentation.home.HomeScreen
import com.zouviro.games.dota2.content.Dota2ContentRepository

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

@Composable
fun Dota2Navigation() {
    val navController = rememberNavController()

    val context = LocalContext.current
    val repository = remember(context) {
        Dota2ContentRepository(context.applicationContext)
    }

    val homeViewModel: Dota2ViewModel = viewModel(
        factory = remember(repository) {
            Dota2ViewModel.factory(repository)
        }
    )

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val selectedIndex = destinations.indexOfFirst { destination ->
        currentDestination?.hierarchy?.any {
            it.route == destination.route
        } == true
    }.coerceAtLeast(0)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            DotaBottomNavigation(
                selectedIndex = selectedIndex,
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
                    language = "en",
                    onCategoryClick = { category ->
                        homeViewModel.selectCategory(category)
                    },
                    onItemClick = {
                        navController.navigate("explore")
                    }
                )
            }

            composable("explore") {
                DotaPlaceholderScreen("Explore")
            }

            composable("favorites") {
                DotaPlaceholderScreen("Favorites")
            }

            composable("settings") {
                DotaPlaceholderScreen("Settings")
            }
        }
    }
}

@Composable
private fun DotaBottomNavigation(
    selectedIndex: Int,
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
                            text = destination.label,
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

