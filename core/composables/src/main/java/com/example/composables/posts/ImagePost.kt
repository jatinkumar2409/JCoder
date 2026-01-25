package com.example.composables.posts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.composables.AppTheme.primaryColor
import com.example.utils.generic.toLocalTime

@Composable
fun ImagePost(isUser : Boolean = false ,isHome : Boolean = false , onDelete : (String) -> Unit = {}  , onReport : (contentId : String , contentType : String) -> Unit, imagePost : ImagePostForUi = ImagePostForUi(
    postId = "" , userProfile = "" , userName = "Jatin Kumar" , caption = "This is a sample caption hdhdn sdsds ndsjdjsds dshdh" , imageUrls = listOf("" , "")
)  , onProfileClick : (String)-> Unit ={} , onCommentClick : (postId : String) -> Unit = {} , onSaveClick : (status : Boolean , postId : String) -> Unit = { a, b ->} , onLikeClick : (status : Boolean , postId : String) -> Unit = {a , b ->}) {
    var isLiked by rememberSaveable {
        mutableStateOf(imagePost.isLikedByUser)
    }
    var isSaved by rememberSaveable {
        mutableStateOf(imagePost.isSaved)
    }
    var expanded by remember { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp.dp
    Column(modifier = Modifier.fillMaxWidth() , horizontalAlignment = Alignment.CenterHorizontally){
        Row(modifier = Modifier.fillMaxWidth().padding(3.dp) , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.SpaceBetween){
            Row( verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = imagePost.userProfile, contentDescription = "user profile",
                    placeholder = ColorPainter(Color.Gray), error = ColorPainter(Color.DarkGray),
                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).clickable{
                        onProfileClick(imagePost.userId)
                    } ,
                    contentScale = ContentScale.Crop
                )
                Text(text = imagePost.userName, fontSize = 18.sp, modifier = Modifier.padding(3.dp).clickable{
                    onProfileClick(imagePost.userId)
                })
            }
            Row{
                 IconButton(onClick = {
                     if (isHome){
                         onDelete(imagePost.postId)
                     }
                     if(!isUser){
                         onReport(imagePost.postId , "post")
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
        Spacer(modifier = Modifier.height(2.dp))
        val pageCount = rememberPagerState(pageCount = {imagePost.imageUrls.size})
        HorizontalPager(state = pageCount) { page ->
            Box(modifier = Modifier.fillMaxWidth().height(height * 0.6f)) {
                AsyncImage(
                    model = imagePost.imageUrls[page],
                    contentDescription = "imageUrl",
                    modifier = Modifier.fillMaxWidth().height(height * 0.6f)
                        .clip(RoundedCornerShape(12.dp)).padding(2.dp),
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.Red),
                    error = ColorPainter(
                        Color.Blue
                    )
                )
                if (imagePost.imageUrls.size > 1) {
                    Box(modifier = Modifier.align(Alignment.TopEnd)
                     .padding(4.dp)) {
                        Card(modifier = Modifier.wrapContentSize() , shape = CircleShape , colors = CardDefaults.cardColors(containerColor = Color.Gray)) {
                            Text(
                                text = "${pageCount.currentPage + 1}/${imagePost.imageUrls.size}",
                                fontSize = 20.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = imagePost.caption,
                fontSize = 18.sp,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.clickable {
                    expanded = !expanded
                }.animateContentSize().padding(2.dp),
                maxLines = if (expanded) Int.MAX_VALUE else 2
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${imagePost.likes} likes • ${imagePost.whenUploaded.toLocalTime()}",
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(modifier = Modifier.fillMaxWidth() , horizontalArrangement = Arrangement.SpaceAround) {
            IconButton(onClick = {
                isLiked = !isLiked
                onLikeClick(isLiked , imagePost.postId)
            }){
                    Icon(imageVector = if(isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like" , tint = primaryColor)
            }
            IconButton(onClick = {
                    onCommentClick(imagePost.postId)
            }){
                Icon(imageVector = Icons.Outlined.ModeComment , contentDescription = "Comment" , tint = primaryColor)
            }
            IconButton(onClick = {
                isSaved = !isSaved
                onSaveClick(isSaved , imagePost.postId)
            }){

                Icon(imageVector = if (!isSaved) Icons.Default.BookmarkBorder else Icons.Default.Bookmark , contentDescription = "Save" , tint = primaryColor)
            }
        }
    }
}

data class ImagePostForUi(
    val postId : String,
    val userProfile : String,
    val userName : String,
    val caption : String,
    val imageUrls : List<String>,
    val likes : Int = 0,
    val whenUploaded : Long = 0L,
    val isLikedByUser : Boolean = false,
    val userId : String = "",
    val isSaved : Boolean = false
)