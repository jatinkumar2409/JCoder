package com.example.post_ui.screens.postText

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.utils.AppButton
import com.example.composables.utils.getSystemTheme
import com.example.utils.postUtils.PostUploadService

@Composable
fun PostTextScreen(viewModel : PostTextViewModel , onClick : () -> Unit , onBack : () -> Unit) {
    BackHandler(true) {
      onBack()
    }
var textWithCode by rememberSaveable() {
    mutableStateOf("")
}
    var tags by remember {
        mutableStateOf("")
    }
    var appMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    var enabled by rememberSaveable {
        mutableStateOf(true)
    }
    getSystemTheme {
        appMode = it
    }
    val context = LocalContext.current
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    Scaffold(modifier = Modifier
        .fillMaxSize()
        .background(appMode) , topBar = {
        GenericAppBar {
            onBack()
        }
    }) { ip ->
        Spacer(modifier = Modifier.height(12.dp))
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(ip).verticalScroll(rememberScrollState()) , verticalArrangement = Arrangement.SpaceBetween) {
            TextField(
                value = textWithCode, onValueChange = {
                    if (it.length <= 500) {
                        textWithCode = it
                    }
                }, placeholder = {
                    Text(text = "Write your text here. Use ``` for code blocks")
                }, modifier = Modifier.fillMaxWidth(),
                maxLines = 16,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent
                )
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tags",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 24.sp,
                    modifier = Modifier.padding(12.dp)
                )
                TextField(
                    value = tags, onValueChange = {
                        if (it.length <= 200) {
                            tags = it
                        }
                    }, placeholder = {
                        Text(text = "Separate tags by comma")
                    }, modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppButton(text = "Post", enabled = enabled, onClick = {
                    if (networkStatus) {
                     viewModel.getToken { it ->
                         val intent = Intent(context.applicationContext , PostUploadService::class.java).apply {
                             putExtra("caption" , textWithCode)
                             putExtra("tags" , tags)
                             putExtra("token" , it)
                             putExtra("contentType", "text")
                         }
                         ContextCompat.startForegroundService(context.applicationContext , intent)
                         onClick()
                         enabled = false
                     }
                    } else {
                        Toast.makeText(context, "Connect to internet", Toast.LENGTH_SHORT).show()
                    }
                }, appMode = appMode)

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}