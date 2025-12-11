package com.example.composables.utils


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.example.composables.AppTheme.AppMode
import com.example.composables.AppTheme.ThemeOptions
import com.example.composables.AppTheme.black
import com.example.composables.AppTheme.white


@Composable
fun getSystemTheme(value : (Color) -> Unit){
    if(AppMode.theme == ThemeOptions.Light){
    value(white)
    }
    else if(AppMode.theme == ThemeOptions.Dark){
        value(black)
    }
    else {
        if (isSystemInDarkTheme()) {
          value(black)
        } else {
            value(white)
        }
    }
}