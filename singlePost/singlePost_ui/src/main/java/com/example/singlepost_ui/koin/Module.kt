package com.example.singlepost_ui.koin

import com.example.singlepost_ui.screens.singlePost.SinglePostViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val singlePostUiModule = module {
    viewModel {
        SinglePostViewModel(
            get() , get() , get() , get() , get() , get()
        )
    }
}