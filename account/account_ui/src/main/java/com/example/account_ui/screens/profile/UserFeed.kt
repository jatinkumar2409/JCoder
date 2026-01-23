package com.example.account_ui.screens.profile

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.feed.FeedList
import com.example.composables.utils.BinaryDialog
import com.example.composables.utils.CommentBottomSheet
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun UserFeed(
    content : @Composable () -> Unit ,
    viewModel: UserFeedViewModel, uid : String , userName : String , userProfile : String , networkStatus : Boolean) {
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val commentsList = viewModel.commentsList
    val isCommentsLoading by viewModel.isCommentsLoading
    LaunchedEffect(Unit) {
        viewModel.getPosts(uid)
    }
    var colorMode by remember {
        mutableStateOf(androidx.compose.ui.graphics.Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    val player = viewModel.player
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val playingPostId by viewModel.playingPostId.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val user = viewModel.user

    if (posts.error.isNotEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Something went wrong")
        }
    }
    else {

        var showDialog by remember {
            mutableStateOf(false)
        }
        var showDeleteDialog by remember {
            mutableStateOf(false)
        }
        var dialogState by remember {
            mutableStateOf<dialogText?>(null)
        }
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
                            Toast.makeText(context, "Comment Deleted", Toast.LENGTH_SHORT)
                                .show()
                        }) {
                            Toast.makeText(
                                context,
                                "Failed to delete comment",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        dialogState = null
                        showDialog = false
                    } else {
                        dialogState = null
                        showDialog = false
                    }
                }) {}
        }
        var currentPost by remember {
            mutableStateOf("")
        }
        if (showBottomSheet && currentPost.trim().isNotEmpty()) {
            CommentBottomSheet(
                onDismiss = {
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
                        Toast.makeText(context, "Failed to add Comment", Toast.LENGTH_SHORT)
                            .show()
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
        val listState = rememberLazyListState()
        var currentPostToDelete by rememberSaveable {
            mutableStateOf("")
        }
        if (showDeleteDialog){
            BinaryDialog(text = "Are you sure to delete this post?" , leftText = "Cancel" , rightText = "Delete" ,
                onLeftClick = {
                    showDeleteDialog = false
                } , onRightClick = {
                    if (networkStatus) {
                        if (currentPostToDelete.trim().isNotEmpty()) {
                            viewModel.deletePost(postId = currentPostToDelete, onSuccess = {
                                Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show()
                            }, onFailure = {
                                Toast.makeText(context, "Failed to delete post", Toast.LENGTH_SHORT)
                                    .show()
                            })
                        }
                        currentPostToDelete = ""
                    }else{
                        Toast.makeText(context, "Connect to internet", Toast.LENGTH_SHORT).show()
                    }
                    showDeleteDialog = false
                }) {}
        }
        LaunchedEffect(Unit) {
            snapshotFlow {
                listState.shouldLoadNextPage()

            }.distinctUntilChanged().collect { it ->
                if (it) {
                    viewModel.getPosts(uid)
                }
            }
        }
        FeedList(
            isLoading = posts.isLoading,
            content = content,
            appMode = colorMode,
            posts = posts.posts.map {
                it.copy(userName = userName, userProfile = userProfile)
            },
            exoplayer = player,
            isHome = true,
            lazyListState = listState,
           playingPostId = playingPostId,
            uid = uid,
            onVideoVisible = {postId ->
                viewModel.playVideo(postId)
            },
            onSaveClick = {status , postId ->
                viewModel.saveOrUnsavePost(status = status , postId = postId , onSuccess = {
                    Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
                } , onFailure = {
                    Toast.makeText(context, "Failed to Save", Toast.LENGTH_SHORT).show()
                })
            },
            onLikeClick = { status , postId ->
                viewModel.changeLikeStatus(status , Like(postId = postId , userId = user?.uid!!))
            },
            onCommentClick = {
                showBottomSheet = true
                currentPost = it
                viewModel.loadComments(it){
                    Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
                }
            },
            onProfileClick = { }
            ,
            onDelete = {
             showDeleteDialog = true
                currentPostToDelete = it
            },
            onPause = {
                viewModel.pause()
            }) {
            viewModel.pause()
        }
    }
}

private fun LazyListState.shouldLoadNextPage() : Boolean{
    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    val totalItems = layoutInfo.totalItemsCount
    return lastVisibleIndex >= totalItems - 1
}

private data class dialogText(val text : String , val leftText : String , val rightText : String , val isOwner : Boolean , val commentId : String)


