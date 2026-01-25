package com.example.composables.utils

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.composables.AppTheme.primaryColor
import com.example.composables.AppTheme.white
import com.example.utils.dataModels.Comment
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentBottomSheet(onDismiss : () -> Unit = {} , comments : List<Comment> = emptyList() , networkStatus : Boolean , isLoading : Boolean , userProfile : String , userId : String  , onAdd : (comment : Comment) -> Unit = {} , onLongClick : (commentId : String , isOwner : Boolean) -> Unit){
    ModalBottomSheet(
        onDismissRequest = { onDismiss() } , modifier = Modifier
    ) {
        if(!networkStatus && comments.isEmpty()){
            NoInternet()
        }
        else if (isLoading){
            LoadingScreen()
        }
        else {
            Box(modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.8f)) {
                if (comments.isEmpty()){
                    Text(text = "No comments yet" , modifier = Modifier.align(Alignment.Center))
                }
                else{
                    CommentsList(modifier = Modifier
                        .fillMaxSize()
                        .padding(72.dp) , comments =  comments , userId = userId){ commentId , isOwner ->
                         onLongClick(commentId , isOwner)
                    }
                }
                AddComment(modifier = Modifier.align(Alignment.BottomCenter) , networkStatus = networkStatus, userProfile = userProfile , onAdd = onAdd)
            }
        }
    }
}

@Composable
private fun CommentsList(modifier: Modifier, comments: List<Comment> , userId : String , onLongClick : (String , Boolean) -> Unit) {
    LazyColumn(modifier = modifier) {
        items(items = comments) { item ->
            Row(modifier = Modifier.fillMaxWidth().pointerInput(Unit){
                detectTapGestures(
                    onLongPress = {
                        Log.d("tagCom" , "item user id is ${item.userId} and userId is $userId")
                        onLongClick(item.commentId , item.userId == userId)
                    }
                )
            } , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(shape = RoundedCornerShape(8.dp))
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        model = item.userProfile,
                        contentDescription = "userProfile",
                        placeholder = ColorPainter(
                            primaryColor
                        ),
                        contentScale = ContentScale.Crop,
                        error = ColorPainter(color = Color.Red)
                    )

                }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = item.userName, fontSize = 14.sp , fontWeight = FontWeight.SemiBold)
                    Text(text = item.text, fontSize = 16.sp )
                }

            }
        }
    }
}

@Composable
fun AddComment(modifier: Modifier , userProfile : String , networkStatus : Boolean , onAdd : (comment : Comment) -> Unit) {
    val context = LocalContext.current
    var commentText by remember {
        mutableStateOf("")
    }
    Row(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(value = commentText, onValueChange = {
            commentText = it
        }, modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = primaryColor
            ), leadingIcon = {
                IconButton(onClick = {}) {
                    AsyncImage(
                        modifier = Modifier,
                        model = userProfile,
                        contentDescription = "userProfile",
                        placeholder = ColorPainter(
                            primaryColor
                        ),
                        error = ColorPainter(color = Color.Red)
                    )
                }
            }, placeholder = {
                Text(text = "Add a comment")
            }, maxLines = 1, trailingIcon = {
                IconButton(onClick = {
                    if (commentText.trim().isNotEmpty()) {
                        if(networkStatus) {
                            onAdd(
                                Comment(
                                    commentId = UUID.randomUUID().toString(), text = commentText
                                )
                            )
                            commentText = ""
                        }
                        else{
                            Toast.makeText(context, "Connect to the internet", Toast.LENGTH_SHORT).show()
                        }
                    }
                }, colors = IconButtonDefaults.iconButtonColors(containerColor = primaryColor)) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "SendMessage",
                        tint = white
                    )
                }
            })
    }
}
@Preview(showBackground = true)
@Composable
fun CommentBottomSheetPreview() {
 CommentBottomSheet(comments = listOf(
     Comment(userName = "jatin Kumar" , text = "This is the comment")
 ) , isLoading = false , networkStatus = true , userProfile = ""  , userId = "", onAdd = {}  ){ a, b ->}
}
