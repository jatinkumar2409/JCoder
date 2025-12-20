package com.example.utils.exoplayer

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class exoplayerInstance(private val context : Context) {
    fun createExoplayer(isRepeat : Boolean) : ExoPlayer{
        return ExoPlayer.Builder(context).build().apply {
            playWhenReady = false
            if (isRepeat) repeatMode = ExoPlayer.REPEAT_MODE_ONE
            setAudioAttributes(
                AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true
            )
        }
    }

    fun playVideo(uri : Uri  , player: ExoPlayer){
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()
        player.playWhenReady = true
    }
   fun pausePlayer(player: ExoPlayer){
       player.playWhenReady = false
   }
    fun resumePlayer(player: ExoPlayer){
        player.playWhenReady = true
    }
    fun clearPlayer(player: ExoPlayer){
        player.release()
    }
}