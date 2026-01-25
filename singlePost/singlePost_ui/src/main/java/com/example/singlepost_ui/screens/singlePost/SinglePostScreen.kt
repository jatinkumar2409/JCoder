package com.example.singlepost_ui.screens.singlePost

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.posts.ImagePost
import com.example.composables.posts.ImagePostForUi
import com.example.composables.posts.TextPost
import com.example.composables.posts.TextPostForUi
import com.example.composables.posts.VideoPost
import com.example.composables.posts.VideoPostForUi
import com.example.composables.utils.BinaryDialog
import com.example.composables.utils.CommentBottomSheet
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.NoInternet
import com.example.utils.dataModels.Like
import kotlin.toString


@Composable
fun SinglePostScreen(postId : String , viewModel: SinglePostViewModel, navigateToReport : (String , String , String) -> Unit ,onProfileClick : (String) -> Unit , onBack : () -> Unit) {
    var showDialog by remember {
        mutableStateOf(false)
    }
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val commentsList = viewModel.commentsList
    val isCommentsLoading by viewModel.isCommentsLoading
    val post by viewModel.post.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val user = viewModel.user
    var dialogState by remember {
        mutableStateOf<dialogText?>(null)
    }
    val context = LocalContext.current
    if (showDialog && dialogState != null) {
        Log.d("tag1212", dialogState.toString())
        BinaryDialog(
            text = dialogState?.text!!,
            leftText = dialogState?.leftText!!,
            rightText = dialogState?.rightText!!,
            onLeftClick = {
                showDialog = false
                dialogState = null
            },
            onRightClick = {
                if (dialogState?.isOwner == true) {
                    viewModel.deleteComment(dialogState?.commentId!!, onSuccess = {
                        Toast.makeText(context, "Comment Deleted", Toast.LENGTH_SHORT).show()
                    }) {
                        Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT)
                            .show()
                    }
                    dialogState = null
                    showDialog = false
                } else {
                    navigateToReport(dialogState?.commentId!! , "comment", user?.uid!!)
                    dialogState = null
                    showDialog = false
                }
            }) {}
    }
    var currentPost by remember {
        mutableStateOf("")
    }
    if (showBottomSheet && currentPost.trim().isNotEmpty()) {
        CommentBottomSheet(onDismiss = {
            showBottomSheet = false
            currentPost = ""
        },
            comments = commentsList,
            networkStatus = networkStatus,
            isLoading = isCommentsLoading,
            userProfile = user?.photoUrl.toString(),
            userId = user?.uid!!,
            onAdd = {
                val comment = it.copy(postId = currentPost)
                viewModel.addComment(comment = comment, onSuccess = {
                    Toast.makeText(context, "Comment Added", Toast.LENGTH_SHORT).show()

                }, onFailure = {
                    Toast.makeText(context, "Failed to add Comment", Toast.LENGTH_SHORT).show()
                })
            }) { commentId, isOwner ->
            if (isOwner) {
                dialogState = dialogText(
                    text = "Are you sure to delete this comment ?",
                    leftText = "Cancel",
                    rightText = "Delete",
                    commentId = commentId,
                    isOwner = true
                )
                showDialog = true
            } else {
                dialogState = dialogText(
                    text = "Do you want to report this comment?",
                    leftText = "Cancel",
                    rightText = "Report",
                    commentId = commentId,
                    isOwner = false
                )
                showDialog = true
            }
        }
    }
    LaunchedEffect(Unit) {
        viewModel.loadPost(postId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize() , topBar = { GenericAppBar {onBack()} }
    ) { ip ->
        if (!networkStatus && post.post == null){
            NoInternet()
        }
        else if (post.isLoading){
            LoadingScreen()
        }
        else if (post.error.isNotEmpty()){
            Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
                Text(text = "Something went wrong")
            }
        }
        else if(post.post != null){
            Column(modifier = Modifier.fillMaxSize().padding(ip)) {
                val userPost = post.post!!
                when (userPost.contentType) {
                    "image" -> ImagePost(
                        isUser = userPost.userId == user?.uid!!,
                        imagePost = ImagePostForUi(
                            postId = userPost.postId,
                            userProfile = userPost.userProfile,
                            userName = userPost.userName,
                            caption = userPost.caption,
                            imageUrls = userPost.imageUrls,
                            likes = userPost.likes,
                            whenUploaded = userPost.createdAt,
                            isLikedByUser = userPost.isLiked,
                            userId = userPost.userId,
                            isSaved = userPost.isSaved
                        ),
                        onProfileClick = onProfileClick,
                        onLikeClick = { status, postId ->
                            viewModel.changeLikeStatus(
                                status,
                                Like(postId = postId, userId = user.uid)
                            )
                        },
                        onSaveClick = { status, postId ->
                            viewModel.saveOrUnsavePost(postId = postId , status = status , onSuccess = {
                                Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
                            }){
                                Toast.makeText(context, "Changes Failed", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onReport = { contentId , contentType ->
                            navigateToReport(contentId , contentType , user.uid)
                        },
                        onCommentClick = { it ->
                            showBottomSheet = true
                            currentPost = it
                            viewModel.loadComments(it) {
                                Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
                            }
                        })

                    "video" -> VideoPost(
                        isUser = userPost.userId == user?.uid!!,
                        videoPost = VideoPostForUi(
                            postId = userPost.postId,
                            userProfile = userPost.userProfile,
                            userName = userPost.userName,
                            caption = userPost.caption,
                            videoUrl = userPost.videoUrl,
                            likes = userPost.likes,
                            whenUploaded = userPost.createdAt,
                            isLikedByUser = userPost.isLiked,
                            userId = userPost.userId,
                            isSaved = userPost.isSaved
                        ),
                        onProfileClick = onProfileClick,
                        onLikeClick = { status, postId ->
                            viewModel.changeLikeStatus(
                                status,
                                Like(postId = postId, userId = user.uid)
                            )
                        },
                        onSaveClick = { status, postId ->
                            viewModel.saveOrUnsavePost(postId = postId , status = status , onSuccess = {
                                Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
                            }){
                                Toast.makeText(context, "Changes Failed", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onReport = { contentId , contentType ->
                            navigateToReport(contentId , contentType , user.uid)
                        },
                        onCommentClick = { it ->
                            showBottomSheet = true
                            currentPost = it
                           viewModel.loadComments(it) {
                                Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
                            }
                        },
                        exoplayer = viewModel.player)

                    "text" -> TextPost(
                        isUser = userPost.userId == user?.uid!!, textPost = TextPostForUi(
                            postId = userPost.postId,
                            userProfile = userPost.userProfile,
                            userName = userPost.userName,
                            likes = userPost.likes,
                            whenUploaded = userPost.createdAt,
                            isLikedByUser = userPost.isLiked,
                            userId = userPost.userId,
                            isSaved = userPost.isSaved,
                            text = userPost.caption,
                        ),
                        onProfileClick = onProfileClick,
                        onLikeClick = { status, postId ->
                            viewModel.changeLikeStatus(
                                status,
                                Like(postId = postId, userId = user.uid)
                            )
                        },
                        onReport = { contentId , contentType ->
                            navigateToReport(contentId , contentType , user.uid)
                        },
                        onSaveClick = { status, postId ->
                            viewModel.saveOrUnsavePost(postId = postId , status = status , onSuccess = {
                                Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
                            }){
                                Toast.makeText(context, "Changes Failed", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onCommentClick = { it ->
                            showBottomSheet = true
                            currentPost = it
                            viewModel.loadComments(it) {
                                Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
                LaunchedEffect(Unit) {
             if (userPost.contentType == "video") viewModel.setVideo(userPost.videoUrl)
                }
            }
        }

    }
}
private data class dialogText(val text : String , val leftText : String , val rightText : String , val isOwner : Boolean , val commentId : String)

