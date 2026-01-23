package com.example.account_ui.screens.profile

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.account_domain.repo.follow.changeFollowStatus
import com.example.account_domain.repo.userDetails.userDetails
import com.example.account_domain.repo.userDetails.userPosts
import com.example.network.networkObserver.networkObserver
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.UserDTO
import com.example.utils.exoplayer.exoplayerInstance
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileScreenViewModel(private val userDetails: userDetails ,private val networkObserver: networkObserver , private val changeFollowStatusVal: changeFollowStatus) : ViewModel() {
    val user = mutableStateOf<Result<UserDTO>>(Result.Loading())
    val auth = FirebaseAuth.getInstance()
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()


 init {
     observeNetworkStatus()
 }
    fun getUser(uid : String){
        user.value = Result.Loading()
        viewModelScope.launch {
           val res =userDetails.getUser(uid , auth.currentUser?.uid!!)
            user.value = res
        }
    }
    fun updateProfile(uri : Uri , token : String , context : Context , onSucess : () -> Unit , onFailure : (String) -> Unit){
        viewModelScope.launch {
            val result = userDetails.updateImage(uri = uri , token = token , context = context)
            if (result is Result.Success){
                val profileChangeRequest = userProfileChangeRequest {
                    photoUri = Uri.parse(result.data)
                }
                auth.currentUser?.updateProfile(profileChangeRequest)?.addOnSuccessListener {
                    auth.currentUser?.reload()
                    onSucess()
                }?.addOnFailureListener { it ->
                    Log.d("tag12", "Exception at setting profile is ${it.message}")
                    onFailure(it.message.toString())
                }

            }
            else if (result is Result.Failure){
                Log.d("tag12", "Exception at setting profile is ${result.e}")
                onFailure(result.e.toString())
            }
        }
    }
    fun observeNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect {
                networkStatus_.value = it
            }
        }
    }
    fun updateUser(name : String? , bio : String?){
        getToken { it ->
            viewModelScope.launch {
                userDetails.updateUser(name , bio , it)
                getUser(auth.uid!!)
            }
        }
    }
    fun changeFollowStatus(status : Boolean , followeeId : String , onSucess: () -> Unit , onFailure : () -> Unit){
        getToken { it ->
            viewModelScope.launch {
               val response =  changeFollowStatusVal.changeFollowStatus(status = status  , token = it, followeeId = followeeId)
              when(response){
                  is Result.Failure -> onFailure()
                  is Result.Loading -> {}
                  is Result.Success -> onSucess()
              }
            }
        }
    }
    fun getToken(onSuccess : (String) -> Unit){
        auth.currentUser?.getIdToken(true)?.addOnSuccessListener { it ->
            onSuccess(it.token!!)
        }
    }
    fun reload(){
        user.value = Result.Loading()
    }

}