package com.example.updates_ui.koin

import com.example.updates_ui.screens.updates.UpdatesScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val updatesUiModule = module {
    viewModel {
        UpdatesScreenViewModel(get() , get())
    }
}