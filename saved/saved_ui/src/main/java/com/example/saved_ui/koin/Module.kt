package com.example.saved_ui.koin

import com.example.saved_ui.screens.save.SavedPostsViewModel
import com.example.saved_ui.screens.save.SavedScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val savedUiModule = module {
    viewModel {
        SavedPostsViewModel(get(), get() , get() , get())
    }
    viewModel {
        SavedScreenViewModel(get() , get())
    }
}