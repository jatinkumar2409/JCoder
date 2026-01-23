package com.example.settings_ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.AppTheme.primaryColor
import com.example.composables.utils.getSystemTheme

@Composable
fun SettingsScreen(viewModel: SettingsScreenViewModel, onBack : () -> Unit ,onLogOut : () -> Unit) {
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    Scaffold(
        modifier = Modifier.fillMaxSize() , topBar = { GenericAppBar {

        }}
    ) { ip->
        Column(
            modifier = Modifier.fillMaxSize().background(colorMode).padding(ip)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp) , horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Dark Mode")
                Switch(checked = isDarkMode , onCheckedChange = {
                    viewModel.changeAppMode()
                })
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "App Name :")
                Text(text = "JCoder")
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Version Name :")
                Text(text = "1.0")
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "Developed By :")
                Text(text = "Jatin Kumar")
            }
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                TextButton(onClick = {

                } , colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent , contentColor = primaryColor)) {
                    Text(text = "Log out")
                }
            }
        }
    }
}