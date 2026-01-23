package com.example.account_ui.screens.profile

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.exoplayer.ExoPlayer
import coil3.compose.AsyncImage
import com.example.composables.AppBar.AppBar
import com.example.composables.posts.VideoPost
import com.example.composables.posts.VideoPostForUi
import com.example.composables.utils.AppButton
import com.example.composables.utils.DetailsDialog
import com.example.composables.utils.NoInternet
import com.example.composables.utils.getSystemTheme
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.UserDTO
import org.koin.androidx.scope.ActivityScopeArchetype

@Composable
fun UserProfileScreen(modifier : Modifier = Modifier, viewModel: ProfileScreenViewModel, feedViewModel: UserFeedViewModel, userId : String ,
                   onUserUploads : () -> Unit){
    var colorMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    val showDialog = remember {
        mutableStateOf(false)
    }
    val authUser = viewModel.auth.currentUser
    getSystemTheme {
        colorMode = it
    }
    LaunchedEffect(userId) {
        if (userId != "user") viewModel.getUser(userId)
        else viewModel.getUser(authUser?.uid!!)
    }


    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isUser = userId == "user" || userId == viewModel.auth.currentUser?.uid!!
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) {
        uri ->
        if(uri != null) {
            viewModel.reload()
            viewModel.getToken { it ->
                viewModel.updateProfile(
                    uri = uri,
                    token = it,
                    context = context.applicationContext,
                    onSucess = {
                       viewModel.getUser(viewModel.auth.currentUser?.uid!!)
                    },
                    onFailure = {
                        viewModel.getUser(viewModel.auth.currentUser?.uid!!)
                        Toast.makeText(
                            context,
                            "Can't update profile at this moment",
                            Toast.LENGTH_SHORT
                        ).show()
                    })
            }
        }
    }

    val user by viewModel.user
    if (!networkStatus && user !is Result.Success){
      NoInternet()
    }
    else {
        when (user) {
            is Result.Success -> {
                val userData = (user as Result.Success<UserDTO>).data
                var isFollowed by remember {
                    mutableStateOf(userData.isFollowed)
                }
                if (showDialog.value){
                    DetailsDialog(user = userData , onDismiss = {
                        showDialog.value = false
                    }) {name, email ->
                      viewModel.updateUser(name , email)
                        showDialog.value = false
                    }
                }
                PullToRefreshBox(isRefreshing = false , onRefresh = {
                    viewModel.reload()
                    viewModel.getUser(userData.uid)
                    feedViewModel.getPosts(userData.uid)
                }) {
                    UserFeed(
                        content = {
                            Profile(modifier, userData, networkStatus, {
                                if (isUser) launcher.launch("image/*")
                            }, onUserUploads, {
                                viewModel.changeFollowStatus(
                                    status = !isFollowed,
                                    followeeId = userData.uid,
                                    onSucess = {
                                        isFollowed = !isFollowed
                                    }) {
                                    Toast.makeText(
                                        context,
                                        "Something went wrong",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }, isFollowed, context, colorMode, isUser, showDialog)
                        },
                        viewModel = feedViewModel,
                        uid = userData.uid,
                        userName = userData.name,
                        userProfile = userData.profilePicture,
                        networkStatus = networkStatus
                    )
                }
            }

            is Result.Loading -> {
                Box(
                    modifier = modifier
                        .fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                Box(
                    modifier = modifier
                        .fillMaxSize(), contentAlignment = Alignment.Center
                ) {
                    Text("Something went wrong")
                }
            }
        }
    }
    }
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Profile(
    modifier: Modifier,
    userData: UserDTO,
    networkStatus: Boolean = true,
    onImagePress : () -> Unit,
    onUserUploads : () -> Unit,
    onFollowStatusChange : () -> Unit ,
    isFollowed : Boolean ,
    context: Context = LocalContext.current,
    colorMode : Color , isUser : Boolean , showDialog : MutableState<Boolean>
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(6.dp)
    ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth() ,
                    verticalAlignment = Alignment.CenterVertically ,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                AsyncImage(
                    model = userData.profilePicture,
                    contentDescription = "profileImage",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(shape = RoundedCornerShape(25.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = {

                                },
                                onPress = {
                                    if (networkStatus) {
                                        onImagePress()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Connect to internet",
                                            Toast.LENGTH_SHORT
                                        )
                                            .show()
                                    }
                                }
                            )
                        } ,
                    contentScale = ContentScale.Crop
                )
                    Row() {
                        Metadata(label = "posts", number = userData.postCount)
                        Spacer(modifier = Modifier.width(8.dp))
                        Metadata(label = "followers", number = userData.follower)
                        Spacer(modifier = Modifier.width(8.dp))
                        Metadata(label = "following", number = userData.following)
                    }
            }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = userData.name, fontSize = 18.sp)
                Text(text = userData.bio , modifier = Modifier.padding(2.dp))
        }
        if (isUser) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AppButton(
                    modifier = Modifier.weight(0.5f),
                    text = "Edit Profile",
                    appMode = colorMode
                ) {
                   showDialog.value = true
                }
                AppButton(
                    modifier = Modifier.weight(0.5f),
                    text = "Your Uploads",
                    appMode = colorMode
                ) {
                    onUserUploads()
                }
            }
        }
        else{
            AppButton(text =if (isFollowed) "Unfollow" else "Follow", appMode = colorMode) {
              onFollowStatusChange()
            }
        }

    }
}


@Composable
fun Metadata(label : String , number : Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = number.toString() , fontWeight = FontWeight.SemiBold , fontSize = 20.sp)
         Text(text = label , fontSize = 14.sp)
    }
}
