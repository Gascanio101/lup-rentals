package com.starter.template.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.starter.template.feature.update.UpdateUiState
import com.starter.template.navigation.AppNavHost
import com.starter.template.navigation.TopLevelDestination
import com.starter.template.styles.theme.AppTheme

/**
 * App shell: bottom navigation + nav host. The bottom bar only shows on top-level destinations;
 * pushed screens (e.g. Detail) take the full height.
 */
@Composable
fun AppRoot(
    navController: NavHostController = rememberNavController(),
    updateState: UpdateUiState = UpdateUiState(),
    onUpdate: () -> Unit = {},
    onDismissUpdate: () -> Unit = {},
    onCheckForUpdates: () -> Unit = {},
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = TopLevelDestination.entries.any { currentDestination.isOn(it) }

    Scaffold(
        containerColor = AppTheme.color.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = AppTheme.color.background,
                    tonalElevation = 0.dp,
                ) {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentDestination.isOn(destination)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigateToTopLevel(destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(destination.label)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedTextColor = AppTheme.color.primary,
                                selectedIconColor = AppTheme.color.primary,
                                indicatorColor = AppTheme.color.primaryContainer,
                                unselectedIconColor = AppTheme.color.onSurfaceVariant,
                                unselectedTextColor = AppTheme.color.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        // Only the bottom padding: each screen's AppScaffold handles the top inset itself.
        Column(Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
            UpdateBanner(
                state = updateState,
                onUpdate = onUpdate,
                onDismiss = onDismissUpdate,
            )
            AppNavHost(
                navController = navController,
                updateState = updateState,
                onCheckForUpdates = onCheckForUpdates,
                onInstallUpdate = onUpdate,
            )
        }
    }
}

private fun NavDestination?.isOn(destination: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(destination.routeClass) } == true

private fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        // Standard tab behaviour: one copy of each tab, state kept when switching back.
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
