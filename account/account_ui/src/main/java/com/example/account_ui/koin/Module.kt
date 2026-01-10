package com.example.account_ui.koin

import com.example.account_ui.screens.profile.ProfileScreenViewModel
import com.example.account_ui.screens.profile.UserFeedViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val accountUiModule = module {
    viewModel {
        ProfileScreenViewModel(get() , get())
    }
    viewModel {
        UserFeedViewModel(get(), get())

    }
}