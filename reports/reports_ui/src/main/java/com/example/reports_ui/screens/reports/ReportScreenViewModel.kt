package com.example.reports_ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.networkObserver.networkObserver
import com.example.reports_domain.repo.reportRepo
import com.example.utils.dataModels.Result
import com.example.utils.dtos.ReportDTO
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class ReportScreenViewModel(private val networkObserver: networkObserver ,private val submitReport : reportRepo) : ViewModel() {
    private val networkStatus_ = MutableStateFlow(networkObserver.currentStatus())
    val networkStatus = networkStatus_.asStateFlow()
    val user = FirebaseAuth.getInstance().currentUser
    init {
        loadNetworkStatus()
    }
    fun loadNetworkStatus(){
        viewModelScope.launch {
            networkObserver.observe().collect {
                networkStatus_.value = it
            }
        }
    }
    fun getToken(onSuccess : (String) -> Unit){
        user?.getIdToken(false)?.addOnSuccessListener {
           onSuccess(it?.token!!)
        }
    }
    fun submitReport(report : ReportDTO , onSuccess : () -> Unit , onFailure : () -> Unit){
        getToken{
            viewModelScope.launch {
                val response = submitReport.submitReport(report = report , token = it)
                when(response){
                    is Result.Loading -> {}
                    is Result.Failure -> onFailure()
                    is Result.Success -> onSuccess()
                }
            }
        }
    }
}