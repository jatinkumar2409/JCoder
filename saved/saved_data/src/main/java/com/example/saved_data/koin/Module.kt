package com.example.saved_data.koin

import com.example.saved_data.impls.loadSavedImpl
import com.example.saved_domain.repos.loadSaved
import org.koin.dsl.module

val savedDataModule = module {
    single<loadSaved> {
        loadSavedImpl()
    }
}