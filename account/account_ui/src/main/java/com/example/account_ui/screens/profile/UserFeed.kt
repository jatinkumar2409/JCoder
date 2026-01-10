package com.example.account_ui.screens.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.feed.FeedList
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO

@Composable
fun UserFeed(
    viewModel: UserFeedViewModel , userProfile: String , userName: String
) {
    var colorMode by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    val player = viewModel.player
    val listState = rememberLazyListState()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val playingIndex by viewModel.playingIndex.collectAsStateWithLifecycle()
    when(posts){
        is Result.Failure -> {
            Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
                Text(text = "Something went wrong")
            }
        }
        is Result.Success ->{
            val postsData = (posts as Result.Success<List<Post>>).data
            val postDto = postsData.map {
                PostDTO(
                    postId = it.postId , userId = it.userId , caption = it.caption , contentType = it.contentType ,
                    imageUrls = it.imageUrls , videoUrl = it.videoUrl , likes = it.likes  ,
                    tags = it.tags , status = it.status , createdAt = it.createdAt , expiredAt = it.expiredAt , userName = userName , userProfile = userProfile
                    )
            }
            FeedList(
                appMode = colorMode,
                posts = postDto,
                exoplayer = player,
                lazyListState = listState,
                playingIndex = playingIndex,
                onVideoVisible = { i, video ->
                    viewModel.playVideo(i , video)
                },
                onPause = {
                    viewModel.pause()
                }) {
                viewModel.pause()
            }
        }
        is Result.Loading -> {
            Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
                CircularProgressIndicator()
            }
        }
    }
}


