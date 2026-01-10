package com.example.composables.utils

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.composables.AppTheme.primaryColor

@Composable
fun AppButton(modifier: Modifier = Modifier, text : String, appMode : Color , onClick : () -> Unit) {
    Button(
        onClick = {onClick()} , modifier = modifier.fillMaxWidth().padding(8.dp) ,colors = ButtonDefaults.buttonColors(
            containerColor = primaryColor  , contentColor = if(appMode == Color.Black) Color.White else Color.Black
        )
    ) {
        Text(text = text)
    }
}