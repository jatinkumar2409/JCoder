package com.example.saved_ui.screens.save

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.network.networkObserver.networkObserver
import com.example.network.save.saveOrUnsavePost
import com.example.saved_domain.repos.loadSaved
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SavedPostsViewModel(private val networkObserver: networkObserver ,
    private val loadSavedPosts: loadSaved , private val exoplayerInstance: exoplayerInstance ,
    private val saveOrUnsavePost: saveOrUnsavePost) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    private val savedPosts_ = MutableStateFlow(SavedPostsObject())
    val savedPosts = savedPosts_.asStateFlow()
    val player = exoplayerInstance.createExoplayer(false)
    private val playingPostId_ = MutableStateFlow<String?>(null)
    val playingPostId = playingPostId_.asStateFlow()
    init {
        observeNetworkStatus()
        loadSavedPosts()
    }
    fun observeNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect{
                networkStatus_.value = it
            }
        }

    }
    fun loadToken(onSuccess : (String) -> Unit){
        user?.getIdToken(false)?.addOnSuccessListener { it ->
            onSuccess(it.token!!)
        }
    }
    private var page = 0
    private fun loadSavedPosts_(token : String){
        if (savedPosts_.value.isLoading) return
        savedPosts_.value = savedPosts_.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
            val response = loadSavedPosts.loadSavedPosts(page = page , token = token)
             page++
             savedPosts_.value = savedPosts_.value.copy(posts = savedPosts_.value.posts + response , isLoading = false)
        }catch (e : Exception){
            Log.d("tag1234" , "Exception at saved screen is ${e.message}")
            savedPosts_.value = savedPosts_.value.copy(error = e.message.toString() , isLoading = false)
        }
        }
    }
    fun loadSavedPosts(){
        if (savedPosts_.value.isLoading) return
        loadToken {
            loadSavedPosts_(it)
        }
    }
    fun playVideo(postId : String){
        playingPostId_.value = postId
        val mediaItem = MediaItem.fromUri(savedPosts_.value.posts.first{ it.postId == postId }.videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }

    fun pause(){
        player.playWhenReady = false
            playingPostId_.value = null
    }

    fun saveOrUnsavePost(status : Boolean , postId : String , onSuccess : () -> Unit , onFailure : () -> Unit){
        viewModelScope.launch {
            val response =  saveOrUnsavePost.saveOrUnsavePost(postId = postId , status = status , userId = user?.uid!!)
            when(response){
                is Result.Success -> onSuccess()
                is Result.Failure -> onFailure()
                is Result.Loading -> {}
            }
        }
    }


    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
 data class SavedPostsObject(
    val posts : List<PostDTO>  = emptyList(),
    val isLoading : Boolean = false ,
    val error : String = ""
)