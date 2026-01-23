package com.example.jcoder.utils

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


    @Serializable
    data class SinglePostScreen(val postId : String) : NavKey

    @Serializable
    object SettingsScreen : NavKey

     @Serializable
    object UpdatesScreen : NavKey
