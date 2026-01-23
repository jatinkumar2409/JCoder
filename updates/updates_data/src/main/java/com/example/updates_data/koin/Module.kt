package com.example.updates_data.koin

import com.example.updates_data.impls.loadUpdatesImpl
import com.example.updates_domain.repo.loadUpdatesRepo
import org.koin.dsl.module

val updatesDataModule = module {
    single<loadUpdatesRepo> {
        loadUpdatesImpl()
    }
}