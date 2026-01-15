package com.example.search_ui.koin

import com.example.search_ui.screens.search.CommentViewModel
import com.example.search_ui.screens.search.SearchScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val searchUiModule = module {
    viewModel {
        SearchScreenViewModel(get() , get() , get() , get())
    }
    viewModel {
        CommentViewModel(get(), get())
    }
}