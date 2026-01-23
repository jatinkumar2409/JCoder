package com.example.auth_ui.screens.signin

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth_domain.repo.signInWithGoogle
import com.example.auth_domain.repo.verifyUser
import com.example.network.networkObserver.networkObserver
import com.example.network.saveToken.saveFcmToken
import com.example.utils.dtos.TokenDTO
import com.example.utils.generic.appInfo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SignInViewModel(private val signInWithGoogle: signInWithGoogle , private val verifyUser: verifyUser , private val networkObserver: networkObserver ,
    private val saveFcmToken: saveFcmToken) : ViewModel() {
    var signInState = mutableStateOf(true)
        private set
    val auth = FirebaseAuth.getInstance()
    val networkStatus = mutableStateOf(networkObserver.currentStatus())
init {
    viewModelScope.launch(Dispatchers.IO) {
        networkObserver.observe().collect{
            networkStatus.value = it
        }
    }
}
    fun signIn(
        context : Activity,
        onSucess : () -> Unit ,
        onError : (String) -> Unit
    ) {
        viewModelScope.launch {
            signInState.value = false
         signInWithGoogle.googleSignIn(context = context , onSuccess = { it ->
             viewModelScope.launch {
              verifyUser.verifyUser(it , onSucess = {
                     onSucess()
                  FirebaseMessaging.getInstance().token.addOnSuccessListener { it ->
                      viewModelScope.launch {
                          saveFcmToken.saveFcmToken(tokenDTO = TokenDTO(token = it , deviceId = appInfo.deviceId(context) , appVersion = appInfo.appVersion() , userId = auth.uid!!))
                      }
                  }
                 } , onError = {
                     auth.signOut()
                     onError(it)
                 })
             }
         } , onError = {
             onError(it)
         })
        }
    }

    fun changeSignInState(boolean: Boolean){
        signInState.value = boolean
    }
}