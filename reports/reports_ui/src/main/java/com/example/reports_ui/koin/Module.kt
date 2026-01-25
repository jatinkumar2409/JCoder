package com.example.reports_ui.koin

import com.example.reports_ui.screens.reports.ReportScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val reportUiModule = module {
    viewModel {
        ReportScreenViewModel(get() , get())
    }
}