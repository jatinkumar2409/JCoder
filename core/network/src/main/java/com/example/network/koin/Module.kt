package com.example.network.koin

import com.example.network.networkObserver.networkObserver
import org.koin.dsl.module

val networkModule = module {
    single{
        networkObserver(get())
    }
}