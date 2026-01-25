package com.example.composables.posts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.colintheshots.twain.MarkdownText
import com.example.composables.AppTheme.black
import com.example.composables.AppTheme.primaryColor
import com.example.utils.generic.toLocalTime

@Composable
fun TextPost(textPost : TextPostForUi = TextPostForUi(
    text = "Hello this is the post   " +
            "``` Hello world ```" , userProfile = "" , userName = "Jatin Kumar"
) , onReport : (String , String) -> Unit , isHome : Boolean = false, onDelete : (String) -> Unit = {}, isUser : Boolean = true, onProfileClick : (String) -> Unit, onSaveClick : (status : Boolean , postId : String) -> Unit, onCommentClick : (postId : String) -> Unit, onLikeClick : (status : Boolean, postId : String) -> Unit
) {
    var isLiked by rememberSaveable {
        mutableStateOf(textPost.isLikedByUser)
    }
  var isSaved by rememberSaveable {
      mutableStateOf(textPost.isSaved)
  }
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()){
        Row(modifier = Modifier.fillMaxWidth().padding(3.dp) , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.SpaceBetween){
            Row( verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = textPost.userProfile, contentDescription = "user profile",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    placeholder = ColorPainter(Color.Blue), error = ColorPainter(Color.Red),
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).clickable{
                        onProfileClick(textPost.userId)
                    }
                )
                Text(text = textPost.userName, fontSize = 18.sp, modifier = Modifier.padding(3.dp).clickable{
                    onProfileClick(textPost.userId)
                })
            }

                IconButton(onClick = {
                    if (isHome){
                        onDelete(textPost.postId)
                    }
                    if (!isUser){
                        onReport(textPost.postId , "post")
                    }
                }) {
                    if(isUser) {
                        if (isHome) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                    else{
                        Icon(imageVector = Icons.Default.Flag , contentDescription = "Report")

                    }
                }

        }
        MarkdownText(
            markdown = textPost.text , maxLines = if(expanded) Int.MAX_VALUE else 12 ,
            color = if(isSystemInDarkTheme()) Color.White else Color.Black  ,
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = "${textPost.likes} likes • ${textPost.whenUploaded.toLocalTime()}" , fontWeight = FontWeight.SemiBold)
        }
        Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceAround) {
                    IconButton(onClick = {
                        isLiked = !isLiked
                        onLikeClick(isLiked , textPost.postId)
                    }) {
                        Icon(
                            imageVector =  if(isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Like",
                            tint = primaryColor
                        )
                }

            IconButton(onClick = {
                onCommentClick(textPost.postId)
            }){
                Icon(imageVector = Icons.Outlined.ModeComment , contentDescription = "Comment" , tint = primaryColor)
            }
            IconButton(onClick = {
                isSaved = !isSaved
                onSaveClick(isSaved , textPost.postId)
            }){
                Icon(imageVector = if (!isSaved) Icons.Default.BookmarkBorder else Icons.Default.Bookmark , contentDescription = "Save" , tint = primaryColor)
            }
        }
    }
}

data class TextPostForUi(
    val postId : String = "" ,
    val text : String  ,
    val userProfile : String,
    val userName : String ,
    val likes : Int = 0 ,
    val whenUploaded : Long = 0L,
    val isLikedByUser : Boolean = false,
    val userId : String = "" ,
    val isSaved : Boolean = false
)