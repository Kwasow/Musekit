package com.kwasow.musekit.koin

import com.kwasow.musekit.ui.screens.home.fork.NoteForkScreenViewModel
import com.kwasow.musekit.ui.screens.home.metronome.MetronomeScreenViewModel
import com.kwasow.musekit.ui.screens.home.settings.SettingsScreenViewModel
import com.kwasow.musekit.ui.screens.worklog.WorklogScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelsModule =
    module {
        viewModel {
            MetronomeScreenViewModel(get(), get())
        }

        viewModel {
            NoteForkScreenViewModel(get(), get(), get(), get(), get())
        }

        viewModel {
            SettingsScreenViewModel(get(), get(), get())
        }

        viewModel {
            WorklogScreenViewModel(get())
        }
    }
