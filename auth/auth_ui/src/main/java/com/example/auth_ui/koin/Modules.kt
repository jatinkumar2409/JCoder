package com.example.auth_ui.koin

import com.example.auth_ui.screens.signin.SignInViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authUiModule = module {
    viewModel<SignInViewModel> {
        SignInViewModel(get() , get() , get() ,get())
    }
}