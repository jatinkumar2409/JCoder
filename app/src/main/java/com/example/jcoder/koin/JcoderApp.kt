package com.example.jcoder.koin

import android.app.Application
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth_data.koin.authDataModule
import com.example.auth_domain.koin.authDomainModule
import com.example.auth_ui.koin.authUiModule
import com.example.jcoder.bottomNav.BottomNavViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

class JcoderApp : Application() {
    override fun onCreate() {
            super.onCreate()
        startKoin {
            androidContext(this@JcoderApp)
            modules(listOf(
                authDomainModule, authUiModule , authDataModule , mainModule
                    ))
        }
    }
}

