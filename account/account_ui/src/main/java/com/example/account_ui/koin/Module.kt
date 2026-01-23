package com.example.account_ui.koin

import com.example.account_ui.screens.profile.ProfileScreenViewModel
import com.example.account_ui.screens.profile.UserFeedViewModel
import com.example.account_ui.screens.uploads.UserUploadsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val accountUiModule = module {
    viewModel {
        ProfileScreenViewModel(get() , get() , get())
    }
    viewModel {
        UserFeedViewModel(get(), get() , get() , get() , get() , get())

    }
    viewModel {
        UserUploadsViewModel(get(), get())
    }
}