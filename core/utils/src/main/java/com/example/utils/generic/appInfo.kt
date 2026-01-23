package com.example.utils.generic

import android.content.Context
import android.provider.Settings

object appInfo {

    fun deviceId(context : Context) : String{
        return Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )
    }
    fun appVersion() : String{
        return "1.0"
    }
}