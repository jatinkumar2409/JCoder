package com.example.feed_ui.screens.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.feed_domain.repo.loadFeedData
import com.example.network.networkObserver.networkObserver
import com.example.network.save.saveOrUnsavePost
import com.example.utils.dataModels.FeedCursor
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.FeedDTO
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FeedScreenViewModel(private val loadFeedData: loadFeedData , private val networkObserver: networkObserver , private val player : exoplayerInstance ,
    private val saveOrUnsavePost: saveOrUnsavePost) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    private val feedData_ = MutableStateFlow<FeedData>(FeedData())
    val feedData = feedData_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    val exoplayer = player.createExoplayer(false)
    private val playingPostId_ = MutableStateFlow<String?>(null)
    val playingPostId = playingPostId_.asStateFlow()
    init {
        getNetworkStatus()
       loadNextWithToken()
    }

    fun getNetworkStatus(){
        viewModelScope.launch {
          networkObserver.observe().collect{
              networkStatus_.value = it
          }
        }
    }
   private fun getToken(onSucess : (token : String) -> Unit){
     user?.getIdToken(false)?.addOnSuccessListener {
         onSucess(it.token!!)
     }
    }
    fun loadNextWithToken(){
        getToken {
            loadNext(it)
        }
    }
   private fun loadNext(token: String){
            if (feedData_.value.isLoading) return
            feedData_.value = feedData_.value.copy(isLoading = true)
            viewModelScope.launch {
                try {
                val response = loadFeedData.getFeedData(token, feedData_.value.feedDto.cursor)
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
            }catch (e : Exception){
                feedData_.value = feedData_.value.copy(error = e.message.toString() , isLoading = false)
            }
            }
    }
    fun playVideo(postId : String){
        playingPostId_.value = postId
        val mediaItem = MediaItem.fromUri(feedData_.value.feedDto.posts.first{ it.postId == postId }.videoUrl)
        exoplayer.setMediaItem(mediaItem)
        exoplayer.prepare()
        exoplayer.playWhenReady = true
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

    fun pause(){
        exoplayer.playWhenReady = false
        playingPostId_.value = null
    }

    override fun onCleared() {
        super.onCleared()
        exoplayer.release()
    }

}

data class FeedData(
    val feedDto : FeedDTO = FeedDTO(posts = emptyList() , cursor = null),
    val isLoading : Boolean = false,
    val error : String = ""
)