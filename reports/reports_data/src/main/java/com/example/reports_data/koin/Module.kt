package com.example.reports_data.koin

import com.example.reports_data.impls.reportImpl
import com.example.reports_domain.repo.reportRepo
import org.koin.dsl.module

val reportDataModule = module {
   single<reportRepo> {
       reportImpl()
   }
}