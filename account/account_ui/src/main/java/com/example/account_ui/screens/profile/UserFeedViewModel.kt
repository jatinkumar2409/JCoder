package com.example.account_ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.account_domain.repo.userDetails.userPosts
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserFeedViewModel( private val exoplayer : exoplayerInstance , private val getPosts : userPosts) : ViewModel() {
    val player = exoplayer.createExoplayer(false)
    val posts_ = MutableStateFlow<com.example.utils.dataModels.Result<List<Post>>>(Result.Loading())
    val posts = posts_.asStateFlow()
    val auth = FirebaseAuth.getInstance()

    private val playingIndex_ = MutableStateFlow<Int?>(null)
    val playingIndex = playingIndex_.asStateFlow()

    init {
        getPosts(auth.currentUser!!.uid)
    }
    fun getPosts(uid : String){
        viewModelScope.launch {
            posts_.value = getPosts.getPosts(uid)

        }
    }
    fun playVideo(index : Int , videoPost : PostDTO){
        playingIndex_.value = index
        val mediaItem = MediaItem.fromUri(videoPost.videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }
    fun pause(){
        player.playWhenReady = false
        playingIndex_.value = null
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}