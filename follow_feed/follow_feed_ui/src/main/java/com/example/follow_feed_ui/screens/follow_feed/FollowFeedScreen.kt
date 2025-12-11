package com.example.follow_feed_ui.screens.follow_feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun FollowFeedScreen(modifier: Modifier = Modifier) {
    Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
        Text(
            text = "Follow Feed Screen"
        )
    }
}