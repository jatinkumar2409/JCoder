package com.example.utils

import androidx.appcompat.app.AppCompatDelegate

object applyTheme {
    fun applyTheme(theme: Theme){
        when(theme) {
            Theme.LIGHT -> {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
            }
            Theme.DARK -> {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            }
            Theme.SYSTEM -> {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
                )
            }
        }

    }
}

enum class Theme{
    LIGHT , DARK , SYSTEM
}