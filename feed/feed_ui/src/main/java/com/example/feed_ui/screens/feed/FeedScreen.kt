package com.example.feed_ui.screens.feed

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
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
import com.example.composables.posts.ImagePost
import com.example.composables.posts.ImagePostForUi
import com.example.composables.posts.TextPost
import com.example.composables.posts.TextPostForUi
import com.example.composables.posts.VideoPost
import com.example.composables.posts.VideoPostForUi
import com.example.composables.utils.BinaryDialog
import com.example.composables.utils.CommentBottomSheet
import com.example.composables.utils.NoInternet
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Result
import com.example.utils.dtos.FeedDTO
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun FeedScreen(viewModel: FeedScreenViewModel,likeViewModel : LikeAndCommentViewModel , onBack : () -> Unit , onProfileClick : (String) -> Unit ){
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val commentsList = likeViewModel.commentsList
    val isCommentsLoading by likeViewModel.isCommentsLoading
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        colorMode = it
    }
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val playingIndex by viewModel.playingIndex.collectAsStateWithLifecycle()
    val feedData by viewModel.feedData.collectAsStateWithLifecycle()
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
                   likeViewModel.deleteComment(dialogState?.commentId!! , onSuccess = {
                       Toast.makeText(context, "Comment Deleted", Toast.LENGTH_SHORT).show()
                   }){
                       Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT).show()
                   }
                   dialogState = null
                   showDialog = false
               }
            else{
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
            likeViewModel.addComment(comment = comment , onSuccess = {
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

    BackHandler(true) {
        onBack()
    }
     val posts = feedData.feedDto.posts
      val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        snapshotFlow {
           listState.shouldLoadNextPage()

        }.distinctUntilChanged().collect { it ->
            if (it){
                viewModel.loadNextWithToken()
            }
        }
    }
    if(!networkStatus && feedData.feedDto.posts.isEmpty()){
        NoInternet()
    }
    else if(networkStatus && feedData.isLoading){
        Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
            CircularProgressIndicator()
        }
    }
    else if(feedData.error.isNotEmpty()){
        Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
            Text(text = "Something went wrong")
        }
    }
    else {
        FeedList(
            appMode = colorMode,
            posts = posts,
            exoplayer = viewModel.exoplayer,
            lazyListState = listState,
            onProfileClick = { it ->
       onProfileClick(it)
            },
            onSaveClick = { status , postId ->
           viewModel.saveOrUnsavePost(status = status , postId = postId , onSuccess = {
               Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
           }){
               Toast.makeText(context, "Changes Failed", Toast.LENGTH_SHORT).show()
           }
            },
            onCommentClick = { it ->
                showBottomSheet = true
                currentPost = it
          likeViewModel.loadComments(it){
              Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
          }
            },
            onLikeClick = { status , postId ->
                likeViewModel.changeLikeStatus(status , Like(postId = postId , userId = user?.uid!!))
            },
            playingIndex = playingIndex,
            onVideoVisible = { i, it ->
                viewModel.playVideo(i, it)
            },
            onPause = {
                viewModel.pause()
            }
        ) { viewModel.pause() }
    }
}
private fun LazyListState.shouldLoadNextPage() : Boolean{
    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    val totalItems = layoutInfo.totalItemsCount
    return lastVisibleIndex >= totalItems - 1
}

private data class dialogText(val text : String , val leftText : String , val rightText : String , val isOwner : Boolean , val commentId : String)