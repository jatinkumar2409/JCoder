package com.example.saved_ui.screens.save

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.commentOnPost.commentOnPost
import com.example.network.postLike.changePostLikeStatus
import com.example.utils.dataModels.Comment
import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Result
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class SavedScreenViewModel(private val changePostLikeStatus: changePostLikeStatus , private val commentOnPostVal : commentOnPost) : ViewModel() {
    val isCommentsLoading = mutableStateOf(false)

    var commentsList = mutableStateListOf<Comment>()
        private set
    fun changeLikeStatus(status : Boolean , like : Like){
        viewModelScope.launch {
            changePostLikeStatus.changePostLikeStatus(like , status)
        }
    }
    val user = FirebaseAuth.getInstance().currentUser
    fun loadComments(postId : String , onFailure : () -> Unit){
        if (commentsList.isNotEmpty()) return
        isCommentsLoading.value = true
        viewModelScope.launch {
            val response = commentOnPostVal.loadComments(postId)
            if (response is com.example.utils.dataModels.Result.Success){
                commentsList.addAll(response.data)
                isCommentsLoading.value = false
            }
            else if(response is com.example.utils.dataModels.Result.Failure){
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
                if (response is com.example.utils.dataModels.Result.Success){
                    commentsList.add(response.data)
                    onSuccess()
                }
                else if(response is com.example.utils.dataModels.Result.Failure){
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
}