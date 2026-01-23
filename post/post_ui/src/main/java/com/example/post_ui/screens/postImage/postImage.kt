package com.example.post_ui.screens.postImage

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.utils.AppButton
import com.example.composables.utils.getSystemTheme
import com.example.utils.postUtils.PostUploadService


@Composable
fun PostImageScreen(
    imageUris: List<Uri>,
    viewModel: PostImageViewModel ,
    onImageLimitBack : () -> Unit ,
    onClick : () -> Unit ,
    onBack : () -> Unit
) {
    if(imageUris.size > 8){
        onImageLimitBack()
    }
    var appMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        appMode = it
    }
    if(imageUris.isEmpty()){
        onBack()
    }
    Scaffold(modifier = Modifier.fillMaxSize().background(appMode) , topBar = {
        GenericAppBar {
            onBack()
        }
    }) { ip ->
        val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
        val configuration = LocalConfiguration.current
        val height = configuration.screenHeightDp.dp
        Column(
            modifier = Modifier
                .fillMaxWidth().padding(ip)
                .verticalScroll(rememberScrollState())
        ) {
            val context = LocalContext.current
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
            val pagerState = rememberPagerState(pageCount = { imageUris.size })
            HorizontalPager(
                state = pagerState, modifier = Modifier
                    .fillMaxWidth()
                    .height(height * 0.6f)
            ) { page ->
                val uri = imageUris[page]
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "imageToEdit",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Caption", fontWeight = FontWeight.SemiBold, fontSize = 24.sp)
                Text("${caption.length}/500")
            }
            TextField(
                value = caption, onValueChange = {
                    if (it.length <= 500) {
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
                if (it.length <= 200) tags = it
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
            AppButton(text = "Post", enabled = enabled , onClick = {
                if (networkStatus) {
                    viewModel.getToken { it ->
                        val intent = Intent(
                            context.applicationContext,
                            PostUploadService::class.java
                        ).apply {
                            putStringArrayListExtra(
                                "urisAsString",
                                ArrayList(imageUris.map { it.toString() })
                            )
                            putExtra("caption", caption)
                            putExtra("tags", tags)
                            putExtra("token", it)
                            putExtra("contentType", "image")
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