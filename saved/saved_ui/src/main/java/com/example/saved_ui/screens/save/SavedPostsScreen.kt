package com.example.saved_ui.screens.save

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composables.feed.FeedList
import com.example.composables.utils.BinaryDialog
import com.example.composables.utils.CommentBottomSheet
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.NoInternet
import com.example.utils.dataModels.Like
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.toString

@Composable
fun SavedPostsScreen(modifier: Modifier = Modifier ,viewModel: SavedPostsViewModel ,savedViewModel : SavedScreenViewModel , navigateToReport : (String , String , String) -> Unit ,onProfileClick : (String) -> Unit , onBack : () -> Unit){
    BackHandler(true){
        onBack()
    }
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val commentsList = savedViewModel.commentsList
    val isCommentsLoading by savedViewModel.isCommentsLoading
    val savedPosts by viewModel.savedPosts.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val playingPostId by viewModel.playingPostId.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val user = viewModel.user
    var showDialog by remember {
        mutableStateOf(false)
    }
    var dialogState by remember {
        mutableStateOf<dialogText?>(null)
    }
    if (showDialog && dialogState != null){
        Log.d("tag1212" , dialogState.toString())
        BinaryDialog(text = dialogState?.text!! , leftText = dialogState?.leftText!! , rightText = dialogState?.rightText!! , onLeftClick = {
            showDialog = false
            dialogState = null
        } , onRightClick = {
            if (dialogState?.isOwner == true){
               savedViewModel.deleteComment(dialogState?.commentId!! , onSuccess = {
                    Toast.makeText(context, "Comment Deleted", Toast.LENGTH_SHORT).show()
                }){
                    Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT).show()
                }
                dialogState = null
                showDialog = false
            }
            else{
                navigateToReport(dialogState?.commentId!! , "comment" , user?.uid!!)
                dialogState = null
                showDialog = false
            }
        }){}
    }
    var currentPost by remember {
        mutableStateOf("")
    }
    if (showBottomSheet && currentPost.trim().isNotEmpty()){
        CommentBottomSheet(onDismiss = {
            showBottomSheet = false
            currentPost = ""
        } , comments = commentsList , networkStatus = networkStatus , isLoading = isCommentsLoading , userProfile = user?.photoUrl.toString() , userId = user?.uid!! , onAdd = {
            val comment = it.copy(postId = currentPost)
            savedViewModel.addComment(comment = comment , onSuccess = {
                Toast.makeText(context, "Comment Added", Toast.LENGTH_SHORT).show()

            } , onFailure = {
                Toast.makeText(context, "Failed to add Comment", Toast.LENGTH_SHORT).show()
            })
        }) { commentId , isOwner ->
            if(isOwner){
                dialogState = dialogText(text = "Are you sure to delete this comment ?" , leftText = "Cancel" , rightText = "Delete" , commentId = commentId , isOwner = true)
                showDialog = true
            }
            else{
                dialogState = dialogText(text = "Do you want to report this comment?" , leftText = "Cancel" , rightText = "Report" , commentId = commentId , isOwner = false)
                showDialog = true
            }
        }
    }
    LaunchedEffect(Unit) {
        snapshotFlow {
            listState.shouldLoadNextPage()
        }.distinctUntilChanged().collect { it ->
            if (it){
               viewModel.loadSavedPosts()
            }
        }
    }
    if (!networkStatus && savedPosts.posts.isEmpty()){
        NoInternet()
    }
    else if(savedPosts.error.isNotEmpty()){
        Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
            Text(text = "Something went wrong")
        }
    }
    else {
        Log.d("tag1" , savedPosts.posts.joinToString(" , "))
        PullToRefreshBox(isRefreshing = false , onRefresh = {
            viewModel.loadSavedPosts()
        }) {
            Column(modifier = Modifier.fillMaxSize()) {
                FeedList(
                    isLoading = savedPosts.isLoading,
                    posts = savedPosts.posts,
                    exoplayer = viewModel.player,
                    playingPostId = playingPostId,
                    lazyListState = listState,
                    onReport = { contentId , contentType ->
                      navigateToReport(contentId , contentType , user.uid)
                    },
                    uid = user?.uid!!,
                    onProfileClick = onProfileClick,
                    onCommentClick = { it ->
                        showBottomSheet = true
                        currentPost = it
                        savedViewModel.loadComments(it) {
                            Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                    onSaveClick = { status, postId ->
                        viewModel.saveOrUnsavePost(status, postId, onSuccess = {
                            Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
                        }) {
                            Toast.makeText(context, "Failed to Save Changes", Toast.LENGTH_SHORT)
                                .show()
                        }
                    },
                    onLikeClick = { status, postId ->
                        savedViewModel.changeLikeStatus(
                            status,
                            Like(postId = postId, userId = user?.uid!!)
                        )

                    },
                    onVideoVisible = { postId ->
                        viewModel.playVideo(postId)
                    },
                    onPause = {
                        viewModel.pause()
                    },
                    onNoVideoVisible = {
                        viewModel.pause()
                    },
                )

            }
        }
    }
}
private fun LazyListState.shouldLoadNextPage() : Boolean{
    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    val totalItems = layoutInfo.totalItemsCount
    return lastVisibleIndex >= totalItems - 1
}
private data class dialogText(val text : String , val leftText : String , val rightText : String , val isOwner : Boolean , val commentId : String)
