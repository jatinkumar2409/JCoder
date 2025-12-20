package com.example.utils.koin

import com.example.utils.exoplayer.exoplayerInstance
import org.koin.dsl.module

val utilsModule = module {
    factory {
        exoplayerInstance(get())
    }
}