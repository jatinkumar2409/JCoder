package com.example.post_ui.screens.postVideo

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.utils.AppButton
import com.example.composables.utils.getSystemTheme
import com.example.utils.postUtils.PostUploadService

@Composable
fun PostVideoScreen(
    uri : String ,
    viewModel: PostVideoViewModel ,
    onClick : () -> Unit,
    onBack : () -> Unit
) {
    if (uri.isEmpty()) {
        onBack()
    }
    var appMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        appMode = it
    }
    Scaffold(modifier = Modifier.fillMaxSize().background(appMode), topBar = {
        GenericAppBar {
            onBack()
        }
    }) { ip ->
        Column(
            modifier = Modifier.fillMaxSize().padding(ip).verticalScroll(rememberScrollState())
        ) {
            val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
            val configuration = LocalConfiguration.current
            val height = configuration.screenHeightDp.dp
            val context = LocalContext.current
            val painter = rememberAsyncImagePainter(
                model = ImageRequest.Builder(context)
                    .data(uri)
                    .size(Size.ORIGINAL)
                    .build()
            )

            Box(
                modifier = Modifier.fillMaxSize().heightIn(height * 0.6f),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painter,
                    contentDescription = "video",
                    modifier = Modifier.fillMaxSize()
                )
            }
            var caption by rememberSaveable() {
                mutableStateOf(
                    ""
                )
            }
            var tags by rememberSaveable() {
                mutableStateOf("")
            }
            var enabled by rememberSaveable {
                mutableStateOf(true)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Caption", fontWeight = FontWeight.SemiBold, fontSize = 24.sp)
                Text("${caption.length}/200")
            }
            TextField(
                value = caption, onValueChange = {
                    if (it.length <= 200) {
                        caption = it
                    }
                }, placeholder = {
                    Text(text = "Write a caption")
                }, modifier = Modifier.fillMaxWidth(),
                maxLines = 5,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent
                )
            )
            Text(
                text = "Tags",
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                modifier = Modifier.padding(12.dp)
            )
            TextField(
                value = tags, onValueChange = {
                if (it.length <= 50) tags = it
            }, placeholder = {
                Text(text = "Seperate tags by comma")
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
                        val intent = Intent(
                            context.applicationContext,
                            PostUploadService::class.java
                        ).apply {
                            putStringArrayListExtra(
                                "urisAsString",
                                ArrayList(listOf(uri))
                            )
                            putExtra("caption", caption)
                            putExtra("tags", tags)
                            putExtra("token", it)
                            putExtra("contentType", "video")
                        }
                        ContextCompat.startForegroundService(context.applicationContext , intent)
                        enabled = false
                        onClick()
                    }

                } else {
                    Toast.makeText(context, "Connect to internet", Toast.LENGTH_SHORT).show()
                }
            }, appMode = appMode)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
