package com.example.jcoder.koin

import android.app.Application
import com.example.account_data.koin.accountDataModule
import com.example.account_ui.koin.accountUiModule
import com.example.auth_data.koin.authDataModule
import com.example.auth_domain.koin.authDomainModule
import com.example.auth_ui.koin.authUiModule
import com.example.feed_module.koin.feedDataModule
import com.example.feed_ui.screens.koin.feedUiModule
import com.example.network.koin.networkModule
import com.example.post_ui.koin.postUiModule
import com.example.reports_data.koin.reportDataModule
import com.example.reports_ui.koin.reportUiModule
import com.example.saved_data.koin.savedDataModule
import com.example.saved_ui.koin.savedUiModule
import com.example.search_data.koin.searchDataModule
import com.example.search_ui.koin.searchUiModule
import com.example.settings_ui.koin.settingsUiModule
import com.example.singlepost_data.koin.singlePostDataModule
import com.example.singlepost_ui.koin.singlePostUiModule
import com.example.updates_data.koin.updatesDataModule
import com.example.updates_ui.koin.updatesUiModule
import com.example.utils.koin.utilsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JcoderApp : Application() {
    override fun onCreate() {
            super.onCreate()
        startKoin {
            androidContext(this@JcoderApp)
            modules(listOf(
                authDomainModule, authUiModule , authDataModule , mainModule , networkModule , postUiModule , utilsModule ,
                accountUiModule , accountDataModule , feedDataModule , feedUiModule , searchUiModule , searchDataModule ,
                savedUiModule , savedDataModule, singlePostUiModule , singlePostDataModule , settingsUiModule , updatesUiModule ,
                updatesDataModule , reportDataModule , reportUiModule
                    ))
        }


    }
}

