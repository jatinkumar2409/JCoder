package com.example.post_ui.screens.post

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

import com.example.composables.AppTheme.white
import com.example.utils.generic.getVideoDuration

@Composable
fun PostScreen(type : Int, onBack : () -> Unit, onNull : () -> Unit, onVideo : (String, Long) -> Unit, onImage : (List<String>) -> Unit, onText : () -> Unit, onVideoDrop : (String) -> Unit) {
    Log.d("tag" , "I am in Post screen")
 BackHandler(true) {
     onBack()
 }
  val context = LocalContext.current.applicationContext
    var uris = remember {
        mutableStateListOf<Uri>()
    }
        when (type) {
            0 -> {
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if (uri == null){
                        onNull()
                    }
                    else {
                        uris.add(uri)
                        onImage(uris.map { it.toString() })
                    }
                }
                LaunchedEffect(Unit) {
                    launcher.launch("image/*")
                }
            }

            1 -> {
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetMultipleContents()
                ) { uri ->
                    if(uri.isEmpty()){
                        onNull()
                    }
                    else {
                        uris.addAll(uri)
                        onImage(uris.map { it.toString() })
                    }
                }
                LaunchedEffect(Unit){
                    launcher.launch("image/*")
                }

            }

            2 -> {
                val visualMediaLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { uri ->
                    if(uri == null){
                        onNull()
                    }
                    else {
                        try {
                            val duration = getVideoDuration(context, uri)
                            if(duration/1000 > 100){
                                onVideoDrop("Video length can't be more than 100 seconds")
                            }
                            else{
                                uris.add(uri)
                                onVideo(uris.first().toString() , duration)
                            }
                        }catch (e : Exception){
                            onNull()
                        }
                    }
                }
                val launcher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetContent()
                ) { uri ->
                    if(uri == null){
                        onNull()
                    }
                    else {
                        try {
                            val duration = getVideoDuration(context, uri)
                            if(duration/1000 > 100){
                                onVideoDrop("Video length can't be more than 100 seconds")
                            }
                            else{
                                uris.add(uri)
                                onVideo(uri.toString() , duration)
                            }
                        }catch (e : Exception){
                            onNull()
                        }
                    }
                }
                LaunchedEffect(Unit){
                   if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU){
                       visualMediaLauncher.launch(
                           PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                   }
                    else{
                        launcher.launch("video/*")
                   }
                }
            }

            3 -> {
              onText()
            }
        }
}