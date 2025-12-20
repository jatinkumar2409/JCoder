package com.example.composables.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SignalWifiConnectedNoInternet4
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun NoInternet(modifier: Modifier = Modifier) {
    Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.SignalWifiConnectedNoInternet4 , contentDescription = "No internet" ,
                tint = com.example.composables.AppTheme.primaryColor)
            Text(text = "No internet connection")
        }
    }
}