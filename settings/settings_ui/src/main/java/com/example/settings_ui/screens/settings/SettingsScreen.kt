package com.example.settings_ui.screens.settings

import android.app.Activity
import android.app.Application
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.AppTheme.primaryColor
import com.example.utils.Theme
import com.example.utils.applyTheme
import com.example.utils.generic.prefDataStore

@Composable
fun SettingsScreen(viewModel: SettingsScreenViewModel, onBack : () -> Unit ,onLogOut : () -> Unit) {
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val selected = when(theme) {
        Theme.LIGHT -> 0
        Theme.DARK -> 1
        Theme.SYSTEM -> 2
    }


     val themeList = listOf(themeMode("Light Mode" , Theme.LIGHT), themeMode("Dark Mode" , Theme.DARK) ,
         themeMode("System Default" , Theme.SYSTEM))
    Scaffold(
        modifier = Modifier.fillMaxSize() , topBar = { GenericAppBar {
    onBack()
        }}
    ) { ip->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(ip)
        ) {
            LazyColumn {
                itemsIndexed(themeList) { i , it ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = it.name)
                        RadioButton(selected = selected == i , onClick = {
                           viewModel.setTheme(it.theme)
                             }
                        )
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp) , horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "App Name :")
                Text(text = "JCoder")
            }
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp) , horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Version Name :")
                Text(text = "1.0")
            }
            Row(modifier = Modifier.fillMaxWidth().padding(4.dp) , horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Developed By :")
                Text(text = "Jatin Kumar")
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)) {
                TextButton(onClick = {
                    onLogOut()
                } , colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent , contentColor = primaryColor)) {
                    Text(text = "Log out")
                }
            }
        }
    }
}
private data class themeMode(val name : String , val theme : Theme)