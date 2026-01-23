package com.example.composables.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composables.AppTheme.primaryColor

@Composable
fun UpdatesIcon(hasUnread : Boolean , onClick : () -> Unit = {}) {
    IconButton(onClick = onClick) {
        BadgedBox(
            badge = {
                if (hasUnread) {
                    Badge(
                        containerColor = primaryColor
                    )
                }
            }
        ) {
            Icon(imageVector = Icons.Default.Notifications , contentDescription = "Updates")
        }
    }
}