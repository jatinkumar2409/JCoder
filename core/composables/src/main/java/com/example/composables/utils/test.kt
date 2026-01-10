package com.example.composables.utils

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.composables.AppTheme.primaryColor

@Preview(showBackground = true)
@Composable
fun TestScreen(modifier: Modifier = Modifier) {
    IconButton(onClick = {}) {
        Icon(imageVector = Icons.Default.FavoriteBorder , contentDescription = "" , modifier = Modifier.size(120.dp))
    }
}