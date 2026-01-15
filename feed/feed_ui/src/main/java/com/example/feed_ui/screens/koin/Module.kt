package com.example.feed_ui.screens.koin

import com.example.feed_ui.screens.feed.FeedScreenViewModel
import com.example.feed_ui.screens.feed.LikeAndCommentViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val feedUiModule = module {
    viewModel {
        FeedScreenViewModel(get() , get() , get() , get())
    }
    viewModel {
        LikeAndCommentViewModel(get() , get())
    }
}