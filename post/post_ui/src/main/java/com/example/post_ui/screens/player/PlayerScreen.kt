package com.example.post_ui.screens.player

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.composables.AppBar.GenericAppBar
import com.example.composables.AppTheme.primaryColor
import com.example.composables.utils.AppButton
import com.example.post_ui.screens.PlayerScreen
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(uri : String , duration : Long ,onBack : () -> Unit , viewModel: PlayerScreenViewmodel , onClick : (String) -> Unit) {
    val sliderState by viewModel.sliderState
    val secondsDuration = max(1, (duration / 1000).toInt());
    val videoUri = Uri.parse(uri)
    val exoPlayer = viewModel.player
    val configuration = LocalConfiguration.current
    val height = configuration.screenHeightDp.dp
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            GenericAppBar {
                viewModel.pausePlayer()
                viewModel.playerState.value = false
                onBack()
            }
        }
    ) { ip ->
        Column(modifier = Modifier.fillMaxSize().padding(ip)) {
         Spacer(modifier = Modifier.height(12.dp))
            AndroidView(factory = {
                PlayerView(it).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                }

            }, modifier = Modifier.fillMaxWidth().heightIn(max = height * 0.6f).clickable{
                if(viewModel.playerState.value){
                    viewModel.pausePlayer()
                }
                else{
                    viewModel.resumePlayer()
                }
            })

            LaunchedEffect(Unit) {
                viewModel.playVideo(videoUri)
                viewModel.playerState.value = true
                viewModel.startSlider()

            }
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Slider(
                    value = sliderState.toFloat(),
                    valueRange = 0f..secondsDuration.toFloat(),
                    onValueChange = { it ->
                        viewModel.changeSliderValue(it.toInt())
                    },
                    modifier = Modifier.fillMaxWidth().align(Alignment.End),
                    colors = SliderDefaults.colors(
                        thumbColor = primaryColor, activeTrackColor = primaryColor
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                AppButton(text = "Next", onClick = {
                    viewModel.pausePlayer()
                    viewModel.playerState.value = false
                    onClick(uri)
                }, appMode = Color.White)
            }
        }
    }
}