package com.example.composables.AppTheme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color

object AppMode{
     val theme = mutableStateOf<ThemeOptions>(ThemeOptions.System)
     fun getThemeByMode(){

     }
 }

 sealed class ThemeOptions{
     object Light : ThemeOptions()
     object Dark : ThemeOptions()
     object System : ThemeOptions()
 }
