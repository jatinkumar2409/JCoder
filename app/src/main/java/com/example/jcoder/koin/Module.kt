package com.example.jcoder.koin

import com.example.jcoder.bottomNav.BottomNavViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mainModule = module {
    viewModel {
        BottomNavViewModel(get())
    }
}