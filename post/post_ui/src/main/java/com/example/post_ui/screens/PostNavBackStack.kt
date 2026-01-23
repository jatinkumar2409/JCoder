package com.example.post_ui.screens

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.AppTheme.white
import com.example.composables.utils.getSystemTheme
import com.example.post_ui.screens.player.PlayerScreenViewmodel
import com.example.post_ui.screens.post.PostScreen
import com.example.post_ui.screens.postImage.PostImageScreen
import com.example.post_ui.screens.postImage.PostImageViewModel
import com.example.post_ui.screens.postText.PostTextScreen
import com.example.post_ui.screens.postText.PostTextViewModel
import com.example.post_ui.screens.postVideo.PostVideoScreen
import com.example.post_ui.screens.postVideo.PostVideoViewModel
import org.koin.compose.viewmodel.koinViewModel
@Composable
fun PostNavBackStack(type : Int, backStack : NavBackStack<NavKey> , onClick : () -> Unit, onBack : () -> Unit){
    Log.d("tag" , "I am in Post Nav back stack")
    val navBackStack = rememberNavBackStack(PostScreens(type))
    var appMode by remember {
        mutableStateOf(Color.Unspecified)
    }
    getSystemTheme {
        appMode = it
    }
    BackHandler(true) {
        onBack()
    }
    Scaffold(modifier = Modifier.fillMaxSize().background(appMode) , topBar = {
        GenericAppBar {
            onBack()
        }
    }) { ip ->
        val context = LocalContext.current
        NavDisplay(
            backStack = navBackStack,
            entryProvider = entryProvider {
                entry<Post> { key ->
                    PostScreen(type = key.type ,onBack = {
                        backStack.removeLastOrNull()
                    } , onNull = {
                        navBackStack.removeLastOrNull()
                    }, onVideo = { uri, duration ->
                        navBackStack.add(PlayerScreen(uri, duration))
                    }, onImage = { it ->
                        navBackStack.add(PostImageScreen(it))

                    }, onText = {
                        navBackStack.add(PostTextScreen)
                    }, onVideoDrop = {
                        Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        navBackStack.removeLastOrNull()
                    })
                }
                entry<PostImageScreen> { key ->
                    val viewModel = koinViewModel<PostImageViewModel>()
                    val imageUris = key.imageUris.map { Uri.parse(it) }
                    PostImageScreen(
                        imageUris = imageUris,
                        viewModel = viewModel,
                        onClick = onClick,
                        onImageLimitBack = {
                            Toast.makeText(
                                context,
                                "You can't upload more than 8 images",
                                Toast.LENGTH_SHORT
                            ).show()
                        }) {
//                        navBackStack.removeLastOrNull()
                        onBack()
                    }
                }

                entry<PostVideoScreen> { key ->
                    val viewModel = koinViewModel<PostVideoViewModel>()
                    PostVideoScreen(uri = key.videoUri, viewModel = viewModel , onClick = onClick) {
                        navBackStack.removeLastOrNull()
                    }
                }
                entry<PlayerScreen> { key ->
                    val viewModel = koinViewModel<PlayerScreenViewmodel>()
                    com.example.post_ui.screens.player.PlayerScreen(
                        uri = key.uri,
                        duration = key.duration,
                        onBack = {
                            navBackStack.removeLastOrNull()
                        },
                        viewModel = viewModel,
                        onClick = {
                            navBackStack.add(PostVideoScreen(it))
                        })
                }
                entry<PostTextScreen> {
                    val viewModel = koinViewModel<PostTextViewModel>()
                    PostTextScreen(viewModel = viewModel , onClick = onClick) {
                       backStack.removeLastOrNull()
                    }
                }
                entry<PostScreens> { key ->
                    if(key.type == 3) navBackStack.add(PostTextScreen)
                    else navBackStack.add(Post(key.type))
                }
            }
        )
    }
}