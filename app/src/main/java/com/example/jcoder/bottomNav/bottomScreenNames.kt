package com.example.jcoder.bottomNav

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


sealed interface BottomNavScreens : NavKey {
    @Serializable
    object BottomScreen : NavKey , BottomNavScreens
    @Serializable
    object FeedScreen : NavKey, BottomNavScreens

    @Serializable
    object SearchScreen : NavKey, BottomNavScreens

    @Serializable
    object FollowerFeedScreen : NavKey, BottomNavScreens

    @Serializable
    data class ProfileScreen(val userId : String = "user") : NavKey, BottomNavScreens
}