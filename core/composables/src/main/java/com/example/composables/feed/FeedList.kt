package com.example.composables.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.media3.exoplayer.ExoPlayer
import com.example.composables.posts.ImagePost
import com.example.composables.posts.ImagePostForUi
import com.example.composables.posts.TextPost
import com.example.composables.posts.TextPostForUi
import com.example.composables.posts.VideoPost
import com.example.composables.posts.VideoPostForUi
import com.example.utils.dataModels.Post
import com.example.utils.dtos.PostDTO

@Composable
fun FeedList(
    content : @Composable () -> Unit = {},
    isLoading : Boolean ,
    isHome : Boolean = false,
    onReport : (String , String) -> Unit ,
    onDelete : (String) -> Unit = {},
    posts: List<PostDTO>,
    exoplayer: ExoPlayer,
    uid : String,
    lazyListState: LazyListState,
    onProfileClick : (String) -> Unit= {},
    onCommentClick : (postId : String) -> Unit = {},
    onSaveClick : (status : Boolean , postId : String) -> Unit = {a , b ->},
    onLikeClick : (status : Boolean , postId : String) -> Unit = {a , b ->},
    playingPostId: String?,
    onVideoVisible: (postId : String) -> Unit,
    onPause: () -> Unit,
    onNoVideoVisible: () -> Unit
) {
    ObserveVideoVisibility(
        listState = lazyListState,
        posts = posts,
        onVideoVisible = onVideoVisible,
        onNoVideoVisible = onNoVideoVisible
    )
    LifecycleObserver {
        onPause()
    }
    LazyColumn(
        state = lazyListState,
    ) {
        item {
            content()
        }
      itemsIndexed(items = posts , key = {i , item -> item.postId}){ index , item ->
          when(item.contentType){
              "text" ->{
                  TextPost(
                      textPost = TextPostForUi(
                          postId = item.postId,
                          text = item.caption,
                          userProfile = item.userProfile,
                          userName = item.userName,
                          likes = item.likes,
                          isSaved = item.isSaved,
                          userId = item.userId,
                          whenUploaded = item.createdAt,
                          isLikedByUser = item.isLiked
                      ), isUser = uid == item.userId , isHome = isHome , onReport = onReport , onDelete = onDelete  , onCommentClick = onCommentClick, onLikeClick = onLikeClick , onSaveClick = onSaveClick , onProfileClick = onProfileClick
                  )
              }
              "image" -> {
                  ImagePost(
                      imagePost = ImagePostForUi(
                          postId = item.postId,
                          imageUrls = item.imageUrls,
                          userProfile = item.userProfile,
                          userName = item.userName,
                          likes = item.likes,
                          isSaved = item.isSaved,
                          userId = item.userId,
                          whenUploaded = item.createdAt,
                          isLikedByUser = item.isLiked,
                          caption = item.caption
                      ), isUser = uid == item.userId , isHome = isHome , onDelete = onDelete , onReport = onReport , onCommentClick = onCommentClick, onLikeClick = onLikeClick  , onSaveClick = onSaveClick , onProfileClick = onProfileClick
                  )
              }
              "video" -> {
                  VideoPost(
                   videoPost = VideoPostForUi(
                       postId = item.postId,
                       userProfile = item.userProfile,
                       userName = item.userName,
                       caption = item.caption,
                       userId = item.userId,
                       videoUrl = item.videoUrl,
                       isSaved = item.isSaved,
                       likes = item.likes,
                       whenUploaded = item.createdAt,
                       isLikedByUser = item.isLiked
                   ), exoplayer = if (playingPostId == item.postId) exoplayer else null  , isUser = uid ==item.userId , onReport = onReport  , isHome = isHome , onDelete = onDelete, onCommentClick = onCommentClick  , onSaveClick = onSaveClick , onLikeClick = onLikeClick , onProfileClick = onProfileClick
                  )
              }
          }
      }
        item {
            if (isLoading){
                Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.Center){
                    CircularProgressIndicator()
                }
            }
        }
    }
}