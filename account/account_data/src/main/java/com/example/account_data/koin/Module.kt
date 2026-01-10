package com.example.account_data.koin

import com.example.account_data.impls.userDetailsImpl
import com.example.account_data.impls.userPostsImpl
import com.example.account_domain.repo.userDetails.userDetails
import com.example.account_domain.repo.userDetails.userPosts
import org.koin.dsl.module

val accountDataModule = module {
    single<userDetails> {
        userDetailsImpl()
    }
    single<userPosts> {
        userPostsImpl()
    }
}