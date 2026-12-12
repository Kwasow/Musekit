package com.kwasow.musekit.ui

import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScope
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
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
import com.kwasow.musekit.ui.composition.LocalMusekitNavigation
import com.kwasow.musekit.ui.composition.MusekitNavigation
import com.kwasow.musekit.ui.screens.fork.NoteForkScreen
import com.kwasow.musekit.ui.screens.metronome.MetronomeScreen
import com.kwasow.musekit.ui.screens.settings.SettingsScreen
import com.kwasow.musekit.ui.screens.worklog.WorklogScreen
import com.kwasow.musekit.utils.ScreenUtils

// ====== Public composables
@Composable
fun App() {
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
        layoutType = musekitMainNavigationSuiteType(currentDestination),
    ) {
        MainContent(navController = navController)
    }
}

@Composable
private fun MainContent(navController: NavHostController) {
    val musekitNavigation =
        remember(navController) {
            MusekitNavigation(
                navigateToWorklog = { navController.navigate(Worklog) },
                navigateBack = { navController.popBackStack() },
            )
        }

    CompositionLocalProvider(LocalMusekitNavigation provides musekitNavigation) {
        NavHost(
            navController = navController,
            startDestination = NoteFork,
        ) {
            fadeComposable<NoteFork> { NoteForkScreen() }
            fadeComposable<Metronome> { MetronomeScreen() }
            fadeComposable<Worklog> { WorklogScreen() }
            fadeComposable<Settings> { SettingsScreen() }
        }
    }
}

@Composable
private fun musekitMainNavigationSuiteType(
    currentDestination: NavDestination?,
): NavigationSuiteType {
    val adaptiveInfo = currentWindowAdaptiveInfoV2()
    val isTopLevel =
        currentDestination == null ||
            TopLevelRoute.entries.any { (_, _, route) ->
                currentDestination.hierarchy.any { it.hasRoute(route::class) }
            }

    return when {
        !isTopLevel -> NavigationSuiteType.None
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
