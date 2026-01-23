package com.example.settings_ui.koin

import com.example.settings_ui.screens.settings.SettingsScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val settingsUiModule = module {
    viewModel {
        SettingsScreenViewModel(get())
    }
}