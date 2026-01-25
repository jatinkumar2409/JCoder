package com.example.composables.posts

import android.util.Log
import androidx.annotation.OptIn
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.composables.AppTheme.primaryColor
import com.example.utils.generic.toLocalTime
import kotlin.Boolean
import kotlin.String
import kotlin.Unit

@OptIn(UnstableApi::class,
        ExperimentalMaterial3Api::class
)
@Composable
fun VideoPost(videoPost : VideoPostForUi = VideoPostForUi(postId = "" , userProfile = "" ,
    userName = "Jatin Kumar" , caption = "This is a sample caption hdhdn sdsds ndsjdjsds dshdhsgds" , videoUrl = "") , onReport : (String , String) -> Unit , onDelete : (String) -> Unit = {}  , isHome : Boolean = false, onProfileClick : (String) -> Unit , exoplayer : ExoPlayer? , isUser : Boolean = false , onSaveClick : (status : Boolean , postId : String) -> Unit ,onCommentClick : (postId : String) -> Unit, onLikeClick : (status : Boolean , postId : String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var isLiked by rememberSaveable {
        mutableStateOf(videoPost.isLikedByUser)
    }
    Log.d("tag1212" , "video url is ${videoPost.videoUrl}")
    var isSaved by rememberSaveable {
        mutableStateOf(videoPost.isSaved)
    }
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp.dp
    Column(modifier = Modifier.fillMaxWidth() , horizontalAlignment = Alignment.CenterHorizontally){
        Row(modifier = Modifier.fillMaxWidth().padding(3.dp) , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.SpaceBetween){
            Row( verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = videoPost.userProfile, contentDescription = "user profile",
                    placeholder = ColorPainter(Color.Blue), error = ColorPainter(Color.Red),
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).clickable{
                        onProfileClick(videoPost.userId)
                    } , contentScale = ContentScale.Crop
                )
                Text(text = videoPost.userName, fontSize = 18.sp, modifier = Modifier.padding(3.dp).clickable{
                    onProfileClick(videoPost.userId)
                })
            }
            Row{
                IconButton(onClick = {
                    if (isHome){
                        onDelete(videoPost.postId)
                    }
                    if (!isUser){
                        onReport(videoPost.postId , "post")
                    }
                }) {
                    if(isUser){
                        if(isHome) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                    else{
                        Icon(imageVector = Icons.Default.Flag , contentDescription = "Report")

                    }
                }
            }
        }

        var isMuted by remember { mutableStateOf(false) }
        LaunchedEffect(exoplayer) {
            isMuted = exoplayer?.volume == 0f
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(modifier = Modifier.fillMaxWidth().heightIn(max = height * 0.6f)){
                AndroidView(factory = {
                           PlayerView(it).apply {
                               player = exoplayer
                               useController = true
                               resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                           }
                } , update = { playerView ->
                    if (playerView.player !== exoplayer) {
                        playerView.player = exoplayer
                    }
                }, modifier = Modifier.fillMaxSize())
            IconButton(onClick = {
                isMuted = !isMuted
                if(isMuted){
                    exoplayer?.volume = 0f
                }
                else{
                    exoplayer?.volume = 1f
                }
            } , modifier = Modifier.align(Alignment.TopEnd)){
                Icon(imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp , contentDescription = "Mute")
            }
           }
        }
         Spacer(modifier = Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = videoPost.caption,
            fontSize = 18.sp,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable {
                expanded = !expanded
            }.animateContentSize().padding(2.dp),
            maxLines = if (expanded) Int.MAX_VALUE else 2
        )
    }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = "${videoPost.likes} likes • ${videoPost.whenUploaded.toLocalTime()}" , fontWeight = FontWeight.SemiBold)
        }
        Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceAround) {
            IconButton(onClick = {
                isLiked = !isLiked
                onLikeClick(isLiked , videoPost.postId)
            }){
                    Icon(imageVector = if(isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder , contentDescription = "Like" , tint = primaryColor)
            }
            IconButton(onClick = {
                onCommentClick(videoPost.postId)
            }){
                Icon(imageVector = Icons.Outlined.ModeComment , contentDescription = "Comment" , tint = primaryColor)
            }
            IconButton(onClick = {
                isSaved = !isSaved
                onSaveClick(isSaved , videoPost.postId)
            }){
                Icon(imageVector = if (!isSaved) Icons.Default.BookmarkBorder else Icons.Default.Bookmark , contentDescription = "Save" , tint = primaryColor)
            }
        }
    }

data class VideoPostForUi(
    val postId : String,
     val userProfile : String,
     val userName : String,
     val caption : String,
     val videoUrl : String,
     val likes : Int = 0,
     val videoLength : Long = 0L,
     val whenUploaded : Long = 0L,
     val isLikedByUser : Boolean = false,
    val userId : String = "" ,
    val isSaved : Boolean = false
)