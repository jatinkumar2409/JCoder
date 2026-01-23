package com.example.singlepost_data.koin

import com.example.singlepost_data.impls.singlePostImpl
import com.example.singlepost_domain.repo.singlePostRepo
import org.koin.dsl.module

val singlePostDataModule = module {
    single<singlePostRepo> {
        singlePostImpl()
    }
}