package com.example.post_ui.screens.postImage

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.networkObserver.networkObserver
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostImageViewModel(private val networkObserver: networkObserver) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    val auth = FirebaseAuth.getInstance()
    init {
        getNetworkStatus()
    }

    fun getNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect { it ->
                networkStatus_.value = it
            }
        }
    }

    fun getToken(onToken : (String) -> Unit){
        auth.currentUser?.getIdToken(true)?.addOnSuccessListener {
            onToken(it.token!!)
        }
    }
}