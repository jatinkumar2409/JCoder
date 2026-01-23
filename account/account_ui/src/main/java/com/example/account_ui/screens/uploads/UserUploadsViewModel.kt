package com.example.account_ui.screens.uploads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.account_domain.repo.userDetails.userUploads
import com.example.network.networkObserver.networkObserver
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UserUploadsViewModel(private val networkObserver: networkObserver , private val userUploadsVal: userUploads) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    private val userUploads_ = MutableStateFlow<Result<List<Post>>>(Result.Loading())
    val userUploads = userUploads_.asStateFlow()
init {
    observeNetworkStatus()
    getUserUploads()
}
    fun observeNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect {
                networkStatus_.value = it
            }
        }
    }
    private fun getToken(onSuccess : (String) -> Unit){
        user?.getIdToken(false)?.addOnSuccessListener {
            onSuccess(it.token!!)
        }

    }
    fun getUserUploads(){
        userUploads_.value = Result.Loading()
        getToken { it ->
            viewModelScope.launch {
                try {
                    userUploads_.value = userUploadsVal.getUserUploads(it)
                }catch (e : Exception){
                    userUploads_.value = Result.Failure(e.message.toString())
                }
            }
            }
        }
    }
