package com.example.post_ui.koin

import com.example.post_ui.screens.player.PlayerScreenViewmodel
import com.example.post_ui.screens.postImage.PostImageViewModel
import com.example.post_ui.screens.postText.PostTextViewModel
import com.example.post_ui.screens.postVideo.PostVideoViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val postUiModule = module {
    viewModel {
        PlayerScreenViewmodel(get())
    }
    viewModel {
        PostImageViewModel(get())
    }
    viewModel {
        PostVideoViewModel(get())
    }
    viewModel {
        PostTextViewModel(get())
    }
}