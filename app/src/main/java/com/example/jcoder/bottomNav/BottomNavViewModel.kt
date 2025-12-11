package com.example.jcoder.bottomNav

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class BottomNavViewModel : ViewModel() {
    val bottomNavState = mutableStateOf<BottomNavScreens>(BottomNavScreens.FeedScreen)

    fun changeBottomNavState(screen: BottomNavScreens) {
        bottomNavState.value = screen
    }
}


