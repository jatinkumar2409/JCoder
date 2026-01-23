package com.example.network.koin

import com.example.network.commentOnPost.commentOnPost
import com.example.network.deletePost.deletePost
import com.example.network.networkObserver.networkObserver
import com.example.network.postLike.changePostLikeStatus
import com.example.network.save.saveOrUnsavePost
import com.example.network.saveToken.saveFcmToken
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
    single {
        saveOrUnsavePost()
    }
    single{
        saveFcmToken()
    }
    single{
        deletePost()
    }
}