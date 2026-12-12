package com.kwasow.musekit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.kwasow.musekit.extensions.fadeComposable
import com.kwasow.musekit.managers.PreferencesManager
import com.kwasow.musekit.managers.ReviewManager
import com.kwasow.musekit.managers.UpdateManager
import com.kwasow.musekit.ui.Main
import com.kwasow.musekit.ui.Worklog
import com.kwasow.musekit.ui.screens.home.HomeScreen
import com.kwasow.musekit.ui.screens.worklog.WorklogScreen
import com.kwasow.musekit.ui.theme.MusekitTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.android.ext.android.inject
import kotlin.getValue

class MainActivity : ComponentActivity() {
    // ====== Fields
    private val preferencesManager by inject<PreferencesManager>()
    private val reviewManager by inject<ReviewManager>()
    private val updateManager by inject<UpdateManager>()

    // ====== Interface methods
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        syncInit()
        asyncInit()

        setContent {
            ComposeApp()
        }
    }

    // ====== Private methods
    @Composable
    private fun ComposeApp() {
        val nightMode by preferencesManager.nightMode.collectAsState(null)
        val navController = rememberNavController()

        MusekitTheme(nightMode = nightMode) {
            NavHost(
                navController = navController,
                startDestination = Main,
            ) {
                fadeComposable<Main> {
                    HomeScreen(
                        navigateToWorklog = {
                            navController.navigate(Worklog) {
                                launchSingleTop =
                                    true
                            }
                        },
                    )
                }
                fadeComposable<Worklog> {
                    WorklogScreen(
                        navigateBack = { navController.popBackStack<Worklog>(inclusive = true) },
                    )
                }
            }
        }
    }

    private fun syncInit() {
        runBlocking {
            updateManager.init()
        }
    }

    private fun asyncInit() {
        lifecycleScope.launch {
            reviewManager.init()
        }
    }
}
