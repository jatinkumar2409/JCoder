package com.example.account_ui.screens.profile

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import com.example.account_domain.repo.userDetails.userPosts
import com.example.network.commentOnPost.commentOnPost
import com.example.network.deletePost.deletePost
import com.example.network.postLike.changePostLikeStatus
import com.example.network.save.saveOrUnsavePost
import com.example.utils.dataModels.Comment
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserFeedViewModel( private val exoplayer : exoplayerInstance , private val getPosts : userPosts , private val saveOrUnsavePost: saveOrUnsavePost ,
    private val commentOnPostVal: commentOnPost , private val changePostLikeStatus: changePostLikeStatus , private val deletePost : deletePost) : ViewModel() {
    val player = exoplayer.createExoplayer(false)
    val posts_ = MutableStateFlow(UserPostsDto())
    val posts = posts_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser

    private val playingPostId_ = MutableStateFlow<String?>(null)
    val playingPostId = playingPostId_.asStateFlow()
    private var page = 0
    fun getPosts(uid : String){
        if (posts_.value.isLoading) return
        posts_.value = posts_.value.copy(isLoading = true)
        viewModelScope.launch {
            try {
                val response = getPosts.getPosts(uid , page)
                posts_.value = posts_.value.copy(posts = posts_.value.posts + response , isLoading = false)
                page++
            }
            catch (e : Exception){
                posts_.value = posts_.value.copy(isLoading = false , error = e.message.toString())
            }
        }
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
            val response = commentOnPostVal.loadComments(postId)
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
                val response =  commentOnPostVal.addComment(comment , it)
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
                val response = commentOnPostVal.deleteComment(commentId , token)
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
    fun playVideo(postId : String){
        playingPostId_.value = postId
        val mediaItem = MediaItem.fromUri(posts_.value.posts.first{ it.postId == postId }.videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }
    fun deletePost(postId : String , onSuccess: () -> Unit , onFailure: () -> Unit){
        getToken { it ->
            viewModelScope.launch {
               val response = deletePost.delete(postId = postId , token = it)
                when(response){
                    is Result.Success ->{
                        onSuccess()
                        page = 0
                        posts_.value = posts_.value.copy(posts = emptyList())
                        getPosts(user?.uid!!)
                    }
                    is Result.Failure -> onFailure()
                    is Result.Loading -> {}
                }
            }
        }
    }
    fun pause(){
        player.playWhenReady = false
        playingPostId_.value = null
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}

data class UserPostsDto(
    val posts : List<PostDTO> = emptyList() ,
    val isLoading : Boolean = false ,
    val error : String = ""

)