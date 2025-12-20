package com.example.post_ui.screens.player

import android.net.Uri
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.utils.exoplayer.exoplayerInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.text.toInt

class PlayerScreenViewmodel(private val exoplayerInstance: exoplayerInstance): ViewModel() {
    val player = exoplayerInstance.createExoplayer(true)
    val playerState = mutableStateOf(false)
    val sliderState = mutableIntStateOf(0)

    fun playVideo(uri : Uri){
        exoplayerInstance.playVideo(uri , player)
    }
    fun pausePlayer(){
        exoplayerInstance.pausePlayer(player)
        playerState.value = false
    }
    fun resumePlayer(){
        exoplayerInstance.resumePlayer(player)
        playerState.value = true
        startSlider()
    }
    fun startSlider(){
        viewModelScope.launch {
           while (playerState.value){
               sliderState.value = (player.currentPosition/1000).toInt()
               delay(1000)
           }
        }
    }
    fun changeSliderValue(value : Int){
        sliderState.value = value
        player.seekTo(value * 1000L)
    }
    override fun onCleared() {
        super.onCleared()
        exoplayerInstance.clearPlayer(player)
    }
}