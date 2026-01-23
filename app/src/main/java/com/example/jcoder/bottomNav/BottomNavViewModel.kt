package com.example.jcoder.bottomNav

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.networkObserver.networkObserver
import com.example.utils.updatesState.updatesState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BottomNavViewModel(private val networkObserver: networkObserver) : ViewModel() {
    val bottomNavState = mutableStateOf<BottomNavScreens>(BottomNavScreens.FeedScreen)
    private val _networkStatus = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = _networkStatus.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
  init {
      getNetworkStatus()
      loadUpdatesState()
  }

    fun changeBottomNavState(screen: BottomNavScreens) {
        bottomNavState.value = screen
    }
    fun getNetworkStatus(){
        viewModelScope.launch(Dispatchers.IO) {
            networkObserver.observe().collect{
                _networkStatus.value = it
            }
        }
    }
    fun loadUpdatesState(){
        viewModelScope.launch {
            updatesState.getStatusFromServer(user?.uid!!)
        }
    }
}


