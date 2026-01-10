package com.example.feed_module.koin

import com.example.feed_domain.repo.loadFeedData
import com.example.feed_module.impls.feedDataImpl
import org.koin.dsl.module

val feedDataModule = module{
    single<loadFeedData>{
        feedDataImpl()
    }
}