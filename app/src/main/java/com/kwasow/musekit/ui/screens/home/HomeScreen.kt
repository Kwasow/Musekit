package com.kwasow.musekit.ui.screens.home

import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kwasow.musekit.extensions.fadeComposable
import com.kwasow.musekit.ui.Metronome
import com.kwasow.musekit.ui.NoteFork
import com.kwasow.musekit.ui.Settings
import com.kwasow.musekit.ui.TopLevelRoute
import com.kwasow.musekit.ui.screens.home.fork.NoteForkScreen
import com.kwasow.musekit.ui.screens.home.metronome.MetronomeScreen
import com.kwasow.musekit.ui.screens.home.settings.SettingsScreen
import com.kwasow.musekit.utils.ScreenUtils

@Composable
fun HomeScreen(navigateToWorklog: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry.value?.destination

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            musekitMainNavigation(
                navController = navController,
                currentDestination = currentDestination,
            )
        },
        layoutType = musekitMainNavigationSuiteType(),
    ) {
        MainContent(navController = navController, navigateToWorklog = navigateToWorklog)
    }
}

// ====== Private composables
@Composable
private fun MainContent(
    navController: NavHostController,
    navigateToWorklog: () -> Unit,
) {
    NavHost(
        navController = navController,
        startDestination = NoteFork,
    ) {
        fadeComposable<NoteFork> { NoteForkScreen() }
        fadeComposable<Metronome> { MetronomeScreen(navigateToWorklog = navigateToWorklog) }
        fadeComposable<Settings> { SettingsScreen() }
    }
}

@Composable
private fun musekitMainNavigationSuiteType(): NavigationSuiteType {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()

    return when {
        ScreenUtils.isWide() -> NavigationSuiteType.NavigationRail
        else -> NavigationSuiteScaffoldDefaults.calculateFromAdaptiveInfo(adaptiveInfo)
    }
}

private fun NavigationSuiteScope.musekitMainNavigation(
    navController: NavController,
    currentDestination: NavDestination?,
) {
    TopLevelRoute.entries.forEach { (nameId, icon, route) ->
        val selected =
            currentDestination?.hierarchy?.any {
                it.hasRoute(route::class)
            } == true

        item(
            icon = {
                Icon(
                    painter = if (selected) icon.filledPainter() else icon.outlinedPainter(),
                    contentDescription = stringResource(id = nameId),
                )
            },
            label = { Text(stringResource(id = nameId)) },
            selected = selected,
            onClick = {
                navController.navigate(route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            },
        )
    }
}
