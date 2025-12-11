package com.example.jcoder.utils

import android.media.Image
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.jcoder.bottomNav.BottomNavScreens

data class BottomNavScreen(
    val screen : BottomNavScreens,
    val unselectedIcon : ImageVector ,
    val selectedIcon  : ImageVector ,

)
