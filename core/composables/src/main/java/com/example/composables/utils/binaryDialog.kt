package com.example.composables.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.composables.AppTheme.primaryColor

@Composable
fun BinaryDialog(text : String , leftText : String , rightText : String , onLeftClick : () -> Unit , onRightClick : () -> Unit , onDismiss : () -> Unit) {
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxWidth().background(colorMode).clip(shape = RoundedCornerShape(6.dp)) , horizontalAlignment = Alignment.CenterHorizontally){
            Spacer(modifier = Modifier.height(8.dp))
            Text(text , fontSize = 18.sp)
            Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceAround) {
                TextButton(onClick = onLeftClick) {
                    Text(text = leftText , color = primaryColor)
                }
                TextButton(onClick = onRightClick) {
                    Text(text = rightText , color = primaryColor)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

        }
    }
}


@Preview(showBackground = true)
@Composable
fun BinaryPreview(modifier: Modifier = Modifier) {
        BinaryDialog(text = "This is the test binary dialog" , onLeftClick = {} , onRightClick = {} , leftText = "Cancel" , rightText = "Delete"){ }
}

