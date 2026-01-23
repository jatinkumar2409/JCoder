package com.example.utils.koin

import com.example.utils.exoplayer.exoplayerInstance
import com.example.utils.generic.prefDataStore
import org.koin.dsl.module

val utilsModule = module {
    factory {
        exoplayerInstance(get())
    }
    single {
        prefDataStore(get())
    }
}