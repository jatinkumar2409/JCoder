package com.example.search_ui.screens.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.network.networkObserver.networkObserver
import com.example.network.save.saveOrUnsavePost
import com.example.search_domain.repos.searchRepo
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.FeedDTO
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchScreenViewModel(private val networkObserver: networkObserver , private val searchRepoVal: searchRepo , private val player : exoplayerInstance ,
    private val saveOrUnsavePost: saveOrUnsavePost) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    private val feedData_ = MutableStateFlow(FeedData())
    val feedData = feedData_.asStateFlow()
    val exoplayer = player.createExoplayer(false)
    private val playingIndex_ = MutableStateFlow<Int?>(null)
    val playingIndex = playingIndex_.asStateFlow()
    private val usersList_ = MutableStateFlow<Result<List<User>>>(Result.Loading())
    val usersList = usersList_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    init {
        observeNetworkStatus()
    }

    fun observeNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect {
                networkStatus_.value = it
            }
        }
    }
    fun getToken(onSuccess : (String) -> Unit){
        user?.getIdToken(false)?.addOnSuccessListener { it ->
        onSuccess(it?.token!!)
        }
    }
    fun loadNext(query: String){
        getToken { it ->
            loadNext_(query , it)
        }
    }
    private fun loadNext_(query: String , token: String){
        if (feedData_.value.isLoading) return
        Log.d("tag1234" , "I am running")

        feedData_.value = feedData_.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val response = searchRepoVal.searchPosts(query , feedData_.value.feedDto.cursor , token)
                if (response.posts.isEmpty()) return@launch
                if(feedData_.value.feedDto.cursor == response.cursor) return@launch
                val mergedPosts =
                    (feedData_.value.feedDto.posts + response.posts)
                        .distinctBy { it.postId }
                feedData_.value = feedData_.value.copy(
                    isLoading = false,
                    feedDto = FeedDTO(
                        posts =mergedPosts,
                        cursor = response.cursor
                    )
                )
                Log.d("tag1234" , feedData_.value.feedDto.posts.joinToString())
            }catch (e : Exception){
                feedData_.value = feedData_.value.copy(error = e.message.toString() , isLoading = false)
                Log.d("tag1234" , e.message.toString())
            }
        }
    }
    fun loadUsers(query: String){
        usersList_.value = Result.Loading()
        viewModelScope.launch {
            val response = searchRepoVal.searchUsers(query)
            usersList_.value = response
        }
    }
    fun saveOrUnsavePost(postId : String , status : Boolean , onSuccess : () -> Unit , onFailure : () -> Unit){
        viewModelScope.launch {
            val response = saveOrUnsavePost.saveOrUnsavePost(postId = postId , userId = user?.uid!! , status = status)
            when(response){
                is Result.Loading -> {}
                is Result.Failure -> onFailure()
                is Result.Success -> onSuccess()
            }
        }
    }

    fun playVideo(index : Int , videoPost : PostDTO){
        playingIndex_.value = index
        val mediaItem = MediaItem.fromUri(videoPost.videoUrl)
        exoplayer.setMediaItem(mediaItem)
        exoplayer.prepare()
        exoplayer.playWhenReady = true
    }
    fun pause(){
        exoplayer.playWhenReady = false
        playingIndex_.value = null
    }

    override fun onCleared(){
        super.onCleared()
        exoplayer.release()
    }

}
data class FeedData(
    val feedDto: FeedDTO = FeedDTO(posts = emptyList() , cursor = null) ,
    val isLoading : Boolean = false ,
    val error : String = ""
)