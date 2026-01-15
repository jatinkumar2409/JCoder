package com.example.composables.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.composables.AppTheme.primaryColor
import com.example.utils.dataModels.User

@Composable
fun DetailsDialog(user: User, onDismiss: () -> Unit , onSave : (name : String? , bio : String?) -> Unit){
    var name by rememberSaveable {
        mutableStateOf(user.name)
    }
    var bio by rememberSaveable {
        mutableStateOf(user.bio)
    }
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    Dialog(onDismissRequest = {}){
        Column(modifier = Modifier.fillMaxWidth().background(colorMode).padding(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Text(text = "Change Details" , fontSize = 20.sp , fontWeight = FontWeight.SemiBold)
            }
            Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceBetween , verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Name" , fontSize = 18.sp)
                OutlinedTextField(value = name , onValueChange = {
                    name = it
                }  , colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.DarkGray , unfocusedContainerColor = Color.Transparent , focusedIndicatorColor = Color.DarkGray , focusedContainerColor = Color.Transparent
                )
                    , maxLines = 1 , modifier = Modifier.fillMaxWidth(0.6f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "About" , fontSize = 18.sp)
                OutlinedTextField(value = bio , onValueChange = {
                   bio = it
                } ,colors = TextFieldDefaults.colors(
                    unfocusedIndicatorColor = Color.DarkGray , unfocusedContainerColor = Color.Transparent , focusedIndicatorColor = Color.DarkGray , focusedContainerColor = Color.Transparent
                ), maxLines = 1 , modifier = Modifier.fillMaxWidth(0.6f))
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.End){
                Button(onClick = onDismiss , colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor
                )){
                    Text(text = "Cancel")
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(onClick = {
                   onSave(if (name == user.name) null else name , if(bio == user.bio) null else bio)
                } , colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor
                ) , enabled = name.trim().isNotEmpty() && bio.trim().isNotEmpty() && (name != user.name || bio != user.bio)){
                   Text(text = "Change")
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun PreviewDialog() {
    DetailsDialog(user = User(name = "Jatin Kumar" , bio = "Hello this is me") , onDismiss = {}){a , b ->}
}