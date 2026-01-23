package com.example.account_data.koin

import com.example.account_data.impls.follow.followStatusImpl
import com.example.account_data.impls.userDetails.userDetailsImpl
import com.example.account_data.impls.userDetails.userPostsImpl
import com.example.account_data.impls.userDetails.userUploadsImpl
import com.example.account_domain.repo.follow.changeFollowStatus
import com.example.account_domain.repo.userDetails.userDetails
import com.example.account_domain.repo.userDetails.userPosts
import com.example.account_domain.repo.userDetails.userUploads
import org.koin.dsl.module

val accountDataModule = module {
    single<userDetails> {
        userDetailsImpl()
    }
    single<userPosts> {
        userPostsImpl()
    }
    single<userUploads> {
        userUploadsImpl()
    }
    single<changeFollowStatus> {
        followStatusImpl()
    }
}