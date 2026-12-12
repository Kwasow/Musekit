package com.kwasow.musekit.ui.components

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

// ====== Public composables
@Composable
fun FadeNavHost(
    navController: NavHostController,
    startDestination: Any,
    builder: NavGraphBuilder.() -> Unit,
) {
    val time = 300
    val enter = { fadeIn(animationSpec = tween(time)) }
    val exit = { fadeOut(animationSpec = tween(time)) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { enter() },
        exitTransition = { exit() },
        popEnterTransition = { enter() },
        popExitTransition = { exit() },
        predictivePopEnterTransition = { enter() },
        predictivePopExitTransition = { exit() },
        builder = builder,
    )
}
