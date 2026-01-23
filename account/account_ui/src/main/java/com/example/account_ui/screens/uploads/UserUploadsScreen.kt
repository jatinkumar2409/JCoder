package com.example.account_ui.screens.uploads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppTheme.black
import com.example.composables.AppTheme.white
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.NoInternet
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.generic.toLocalTime

@Composable
fun UserUploadsScreen(viewModel: UserUploadsViewModel) {
    val userUploads by viewModel.userUploads.collectAsStateWithLifecycle()
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme { colorMode = it
    }
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()

    if (!networkStatus && userUploads !is Result.Success){
        NoInternet()
    }
    else {
        PullToRefreshBox(isRefreshing = false , onRefresh = {
            viewModel.getUserUploads()
        }) {
            when (userUploads) {
                is Result.Failure -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Something went wrong")
                    }
                }

                is Result.Loading -> {
                    LoadingScreen()
                }

                is Result.Success -> {
                    val posts = (userUploads as Result.Success<List<Post>>).data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(items = posts) { item ->
                            UserPost(post = item, colorMode = colorMode)
                        }
                    }

                }
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
fun UserPost(post : Post = Post(contentType = "image" ,
    caption = "this is the test caption" , status = "private") , colorMode : Color = white
){
    val icon = when (post.contentType) {
        "image" -> Icons.Default.Image
        "video" -> Icons.Default.Videocam
        else -> Icons.Default.Code
    }
    Card(
        modifier = Modifier.fillMaxWidth() , colors = CardDefaults.cardColors(containerColor = if (colorMode == black) Color.DarkGray else Color.White) ,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth() , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(imageVector = icon , contentDescription = "icon" , modifier = Modifier.size(60.dp).padding(4.dp))
            Column(modifier = Modifier.fillMaxWidth()){
              Text(text = post.caption , maxLines = 2 , overflow = TextOverflow.Ellipsis)
                Text(text = "status : ${post.status}" , fontSize = 14.sp)
                Text(text = post.createdAt.toLocalTime() , fontSize = 14.sp)
            }
        }
    }
}