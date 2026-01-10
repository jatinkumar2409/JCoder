package com.example.search_data.koin

import com.example.search_data.impls.searchRepoImpl
import com.example.search_domain.repos.searchRepo
import org.koin.dsl.module

val searchDataModule = module {
    single<searchRepo> {
        searchRepoImpl()
    }
}