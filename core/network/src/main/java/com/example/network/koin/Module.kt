package com.example.network.koin

import com.example.network.commentOnPost.commentOnPost
import com.example.network.networkObserver.networkObserver
import com.example.network.postLike.changePostLikeStatus
import org.koin.dsl.module

val networkModule = module {
    single{
        networkObserver(get())
    }
    single {
        changePostLikeStatus()
    }
    single {
        commentOnPost()
    }
}