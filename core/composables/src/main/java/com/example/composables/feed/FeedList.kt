package com.example.composables.feed

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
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
    appMode: androidx.compose.ui.graphics.Color,
    posts: List<PostDTO>,
    exoplayer: ExoPlayer,
    lazyListState: LazyListState,
    onProfileClick : (String) -> Unit= {},
    onCommentClick : (postId : String) -> Unit = {},
    onSaveClick : (status : Boolean , postId : String) -> Unit = {a , b ->},
    onLikeClick : (status : Boolean , postId : String) -> Unit = {a , b ->},
    playingIndex: Int?,
    onVideoVisible: (index: Int, videoPost: PostDTO) -> Unit,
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
                      ), isUser = true , appMode = appMode  , onCommentClick = onCommentClick, onLikeClick = onLikeClick , onSaveClick = onSaveClick , onProfileClick = onProfileClick
                  )
              }
              "image" -> {
                  ImagePost(
                      imagePost = ImagePostForUi(
                          postId = item.postId,
                          imageUrl = item.imageUrls.first().thumbnail,
                          userProfile = item.userProfile,
                          userName = item.userName,
                          likes = item.likes,
                          isSaved = item.isSaved,
                          userId = item.userId,
                          whenUploaded = item.createdAt,
                          isLikedByUser = item.isLiked,
                          caption = item.caption
                      ), isUser = true , onCommentClick = onCommentClick, onLikeClick = onLikeClick  , onSaveClick = onSaveClick , onProfileClick = onProfileClick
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
                   ), exoplayer = if (playingIndex == index) exoplayer else null  , isUser = true , onCommentClick = onCommentClick  , onSaveClick = onSaveClick , onLikeClick = onLikeClick , onProfileClick = onProfileClick
                  )
              }
          }
      }
    }
}