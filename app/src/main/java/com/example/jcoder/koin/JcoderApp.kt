package com.example.jcoder.koin

import android.app.Application
import com.example.auth_data.koin.authDataModule
import com.example.auth_domain.koin.authDomainModule
import com.example.auth_ui.koin.authUiModule
import com.example.network.koin.networkModule
import com.example.post_ui.koin.postUiModule
import com.example.utils.koin.utilsModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class JcoderApp : Application() {
    override fun onCreate() {
            super.onCreate()
        startKoin {
            androidContext(this@JcoderApp)
            modules(listOf(
                authDomainModule, authUiModule , authDataModule , mainModule , networkModule , postUiModule ,
                utilsModule
                    ))
        }


    }
}

