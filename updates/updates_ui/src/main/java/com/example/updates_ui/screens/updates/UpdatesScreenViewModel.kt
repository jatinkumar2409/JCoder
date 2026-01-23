package com.example.updates_ui.screens.updates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.networkObserver.networkObserver
import com.example.updates_domain.repo.loadUpdatesRepo
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.Update
import com.example.utils.updatesState.updatesState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UpdatesScreenViewModel(private val networkObserver: networkObserver , private val loadUpdates : loadUpdatesRepo) : ViewModel() {
    private val updates_ = MutableStateFlow<Result<List<Update>>>(Result.Loading())
    val updates = updates_.asStateFlow()
    private val networkStatus_ = MutableStateFlow<Boolean>(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    init {
        loadNetworkStatus()
        loadUpdates()
        updatesState.changeUnread(false)
        changeUnread()
    }
    fun loadUpdates(){
        updates_.value = Result.Loading()
     viewModelScope.launch {
         updates_.value = loadUpdates.getUpdates(userId = user?.uid!!)
     }
    }
    fun loadNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect {
                networkStatus_.value = it
            }
        }
    }
    fun changeUnread(){
        viewModelScope.launch {
            updatesState.changeUnreadAtDb(user?.uid!!)
        }
    }
}