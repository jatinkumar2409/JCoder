package com.example.auth_ui.screens.signin

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth_domain.repo.signInWithGoogle
import com.example.auth_domain.repo.verifyUser
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SignInViewModel(private val signInWithGoogle: signInWithGoogle , private val verifyUser: verifyUser) : ViewModel() {
    var signInState = mutableStateOf(true)
        private set
    val auth = FirebaseAuth.getInstance()

    fun signIn(
        context : Context,
        onSucess : () -> Unit ,
        onError : (String) -> Unit
    ) {
        viewModelScope.launch {
            signInState.value = false
         signInWithGoogle.googleSignIn(context = context , onSuccess = { it ->
             viewModelScope.launch {
              verifyUser.verifyUser(it , onSucess = {
                     onSucess()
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