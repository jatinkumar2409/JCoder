package com.example.post_ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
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
fun PostNavBackStack(type : Int){
    val navBackStack = rememberNavBackStack(Post(type))
    val context = LocalContext.current
    NavDisplay(
        backStack = navBackStack ,
        entryProvider = entryProvider {
            entry<Post> { key ->
                PostScreen(type = key.type , onNull = {
                    navBackStack.removeAt(navBackStack.size -1)
                } , onVideo = { uri ,duration ->
                    navBackStack.add(PlayerScreen(uri ,duration))
                } , onImage = { it ->
                    navBackStack.add(PostImageScreen(it))
                } , onText = {
                    navBackStack.add(PostTextScreen)
                } , onVideoDrop = {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    navBackStack.removeLastOrNull()
                }){
                    navBackStack.removeLastOrNull()
                }
            }
            entry<PostImageScreen> { key ->
                val viewModel = koinViewModel<PostImageViewModel>()
                val imageUris = key.imageUris.map { Uri.parse(it) }
                PostImageScreen(imageUris = imageUris , viewModel = viewModel , onImageLimitBack = {
                    Toast.makeText(context, "You can't upload more than 8 images", Toast.LENGTH_SHORT).show()
                }){
                    navBackStack.removeLastOrNull()
                }
            }

            entry<PostVideoScreen> { key ->
                val viewModel = koinViewModel<PostVideoViewModel>()
                PostVideoScreen(uri = key.videoUri , viewModel = viewModel){
                    navBackStack.removeLastOrNull()
                }
            }
            entry<PlayerScreen> { key ->
                val viewModel = koinViewModel<PlayerScreenViewmodel>()
                com.example.post_ui.screens.player.PlayerScreen(uri = key.uri , duration = key.duration, onBack = {
                  navBackStack.removeLastOrNull()
                } , viewModel = viewModel , onClick = {
                    navBackStack.add(PostVideoScreen(it))
                })
            }
            entry<PostTextScreen> {
                val viewModel = koinViewModel<PostTextViewModel>()
                PostTextScreen(viewModel = viewModel) {
                    navBackStack.removeLastOrNull()
                }
            }
        }
    )
}