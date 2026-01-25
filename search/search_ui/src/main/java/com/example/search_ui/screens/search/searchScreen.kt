package com.example.search_ui.screens.search

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.composables.AppTheme.primaryColor
import com.example.composables.feed.FeedList
import com.example.composables.utils.BinaryDialog
import com.example.composables.utils.CommentBottomSheet
import com.example.composables.utils.LoadingScreen
import com.example.composables.utils.NoInternet
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.toString


@Composable
fun SearchScreen(modifier: Modifier = Modifier , onBack : () -> Unit , viewModel: SearchScreenViewModel, commentViewModel: CommentViewModel , navigateToReport : (String , String , String) -> Unit , onUserClick : (String) -> Unit , onProfileClick: (String) -> Unit){
    var query by rememberSaveable{
        mutableStateOf("")
    }
    var isPosts by rememberSaveable{
        mutableStateOf(false)
    }
    var switchCheck by rememberSaveable{
        mutableStateOf(false)
    }
    BackHandler(true) {
        onBack()
    }
    val usersList_ by viewModel.usersList.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val focus = LocalFocusManager.current
    Column(modifier = Modifier.fillMaxSize()){
        OutlinedTextField(
            value = query , onValueChange = {
                isPosts = false
                query = it
               if(query.length >= 2 && switchCheck) viewModel.loadUsers(query)
            } , modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp), colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.DarkGray , unfocusedContainerColor = Color.Transparent , focusedIndicatorColor = Color.DarkGray , focusedContainerColor = Color.Transparent
            ),
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search , contentDescription = "Search"  , tint = primaryColor)
            } , placeholder = {
                Text(text = "Search")
            } , keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text , imeAction = ImeAction.Search) ,
            keyboardActions = KeyboardActions(onSearch = {
                 focus.clearFocus(true)
                isPosts = true
               if (query.trim().isNotEmpty() && isPosts) viewModel.loadNext(query)
            })
        )
      if (isPosts){
          SearchFeedScreen(commentViewModel, viewModel, query, navigateToReport , onProfileClick)
      }
        else{
          Row(modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 8.dp) , verticalAlignment = Alignment.CenterVertically , horizontalArrangement = Arrangement.SpaceBetween) {
              Text(text = "Search Users" , fontSize = 18.sp)
              Switch(checked = switchCheck , onCheckedChange = {
                  switchCheck = it
              } , colors = SwitchDefaults.colors(uncheckedThumbColor = primaryColor , checkedThumbColor = primaryColor , uncheckedTrackColor = Color.LightGray , checkedTrackColor = Color.LightGray))
          }
            if(switchCheck){
             if(!networkStatus && usersList_ is Result.Loading){
                 NoInternet()
             }
                else{
                   when(usersList_){
                       is Result.Loading -> {
                           LoadingScreen()
                       }
                       is Result.Failure -> {
                           Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
                               Text(text = "Something went wrong")
                           }
                       }
                       is Result.Success -> {
                           val usersList = (usersList_ as Result.Success<List<User>>).data
                              ShowUsersList(usersList) { it ->
                               onUserClick(it)
                              }
                       }
                   }
             }
            }
      }
    }
}

@Composable
private fun SearchFeedScreen(
    commentViewModel: CommentViewModel,
    viewModel: SearchScreenViewModel,
    query: String,
    navigateToReport : (String , String , String) -> Unit ,
    onProfileClick: (String) -> Unit
) {
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    val commentsList = commentViewModel.commentsList
    val isCommentsLoading by commentViewModel.isCommentsLoading
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }

    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val playingPostId by viewModel.playingPostId.collectAsStateWithLifecycle()
    val feedData by viewModel.feedData.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val user = viewModel.user
    var showDialog by remember {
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
                    commentViewModel.deleteComment(dialogState?.commentId!!, onSuccess = {
                        Toast.makeText(context, "Comment Deleted", Toast.LENGTH_SHORT).show()
                    }) {
                        Toast.makeText(context, "Failed to delete comment", Toast.LENGTH_SHORT)
                            .show()
                    }
                    dialogState = null
                    showDialog = false
                } else {
                    navigateToReport(dialogState?.commentId!! , "comment" , user?.uid!!)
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
                commentViewModel.addComment(comment = comment, onSuccess = {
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


    val posts = feedData.feedDto.posts
    val listState = rememberLazyListState()
    LaunchedEffect(Unit) {
        snapshotFlow {
            listState.shouldLoadNextPage()

        }.distinctUntilChanged().collect { it ->
            if (it) {
                viewModel.loadNext(query)
            }
        }
    }
    if (!networkStatus && feedData.feedDto.posts.isEmpty()) {
        NoInternet()
    }
    else if(feedData.error.isNotEmpty()){
         Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
             Text(text = "Something went wrong")
         }
    }
    else {
        FeedList(
            isLoading = feedData.isLoading,
            posts = posts,
            exoplayer = viewModel.exoplayer,
            lazyListState = listState,
            uid = user?.uid!!,
            onProfileClick = { it ->
                onProfileClick(it)
            },
            onCommentClick = { it ->
                showBottomSheet = true
                currentPost = it
                commentViewModel.loadComments(it) {
                    Toast.makeText(context, "Failed to load Comments", Toast.LENGTH_SHORT).show()
                }
            }, onReport = {contentId , contentType ->
                navigateToReport(contentId , contentType , user.uid)

            }
            ,
            onSaveClick = { status , postId ->
            viewModel.saveOrUnsavePost(postId = postId , status = status , onSuccess = {
                Toast.makeText(context, "Changes Saved", Toast.LENGTH_SHORT).show()
            }){
                Toast.makeText(context, "Changes Failed", Toast.LENGTH_SHORT).show()
            }
            },
            onLikeClick = { status, postId ->
                commentViewModel.changeLikeStatus(
                    status,
                    Like(postId = postId, userId = user.uid)
                )
            },
            playingPostId = playingPostId ,
            onVideoVisible = { postId ->
                viewModel.playVideo(postId)
            },
            onPause = {
                viewModel.pause()
            }
        ) { viewModel.pause() }
    }
}


@Composable
fun ShowUsersList(usersList : List<User> , onUserClick : (String) -> Unit){
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(items = usersList){ item ->
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clickable {
                    onUserClick(item.uid)
                } , horizontalArrangement = Arrangement.spacedBy(8.dp) , verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(model = item.profilePicture , contentDescription = "Profile" , modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape) ,
                    contentScale = ContentScale.Crop,
                    placeholder = ColorPainter(Color.LightGray) , error = ColorPainter(primaryColor)
                )
                Text(text = item.name , fontSize = 18.sp)
            }
        }
    }
}

private fun LazyListState.shouldLoadNextPage() : Boolean{
    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    val totalItems = layoutInfo.totalItemsCount
    return lastVisibleIndex >= totalItems - 3
}

private data class dialogText(val text : String , val leftText : String , val rightText : String , val isOwner : Boolean , val commentId : String)