package com.example.singlepost_ui.screens.singlePost

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.network.commentOnPost.commentOnPost
import com.example.network.networkObserver.networkObserver
import com.example.network.postLike.changePostLikeStatus
import com.example.network.save.saveOrUnsavePost
import com.example.singlepost_domain.repo.singlePostRepo
import com.example.utils.dataModels.Comment
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SinglePostViewModel(private val networkObserver: networkObserver ,private val singlePostRepoVal: singlePostRepo ,
    private val exoplayer : exoplayerInstance , private val saveOrUnsavePost: saveOrUnsavePost ,
    private val changePostLikeStatus: changePostLikeStatus , private val commentOnPost: commentOnPost) : ViewModel() {
   private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    private val post_ = MutableStateFlow(PostData())
    val post = post_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    val player = exoplayer.createExoplayer(false)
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

    fun loadPost(postId : String){
       post_.value = post_.value.copy(isLoading = true)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = singlePostRepoVal.loadPost(postId , user?.uid!!)
                post_.value = post_.value.copy(isLoading = false , post = response)
            } catch (e: Exception) {
                post_.value = post_.value.copy(isLoading = false, error = e.message.toString())
            }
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
    val isCommentsLoading = mutableStateOf(false)

    var commentsList = mutableStateListOf<Comment>()
        private set
    fun changeLikeStatus(status : Boolean , like : Like){
        viewModelScope.launch {
            changePostLikeStatus.changePostLikeStatus(like , status)
        }
    }

    fun loadComments(postId : String , onFailure : () -> Unit){
        if (commentsList.isNotEmpty()) return
        isCommentsLoading.value = true
        viewModelScope.launch {
            val response = commentOnPost.loadComments(postId)
            if (response is Result.Success){
                commentsList.addAll(response.data)
                isCommentsLoading.value = false
            }
            else if(response is Result.Failure){
                isCommentsLoading.value = false
                onFailure()
            }
        }
    }

    private fun getToken(onSuccess : (String) -> Unit){
        user?.getIdToken(true)?.addOnSuccessListener {
            onSuccess(it.token.toString())
        }

    }


    fun addComment(comment : Comment , onSuccess : () -> Unit , onFailure: () -> Unit){
        getToken {
            viewModelScope.launch {
                val response =  commentOnPost.addComment(comment , it)
                if (response is Result.Success){
                    commentsList.add(response.data)
                    onSuccess()
                }
                else if(response is Result.Failure){
                    onFailure()
                }
            }
        }
    }
    fun deleteComment(commentId : String , onSuccess: () -> Unit , onFailure: () -> Unit){
        getToken { token ->
            viewModelScope.launch {
                val response = commentOnPost.deleteComment(commentId , token)
                if (response is Result.Success){
                    commentsList.remove(commentsList.find {
                        it.commentId == commentId
                    })
                    onSuccess()
                }
                else{
                    onFailure()
                }
            }
        }
    }

    fun setVideo(videoUrl : String){
        val mediaItem = MediaItem.fromUri(videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }
}

data class PostData(val post : PostDTO? = null , val isLoading : Boolean = false , val error : String = "")