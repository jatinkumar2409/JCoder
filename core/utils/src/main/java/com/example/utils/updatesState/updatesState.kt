package com.example.utils.updatesState

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess

object updatesState {
    var hasUnread by mutableStateOf(false)
    private val client = httpClient(
        requestTimeout = 15_000 , connectTimeout = 12_000 , socketTimeout = 15_000
    )
     fun changeUnread(hasUnread : Boolean){
       updatesState.hasUnread = hasUnread
    }
    suspend fun getStatusFromServer(userId : String){
        try{
        val response = client.get("/isUpdatesUnread?userId=$userId").body<Boolean>()
         hasUnread = response
            Log.d("tag1212" , "isUpdatesUnread is $hasUnread")
       }catch (e : Exception){}
    }
    suspend fun changeUnreadAtDb(userId: String){
        try {
            client.get("/setRead?userId=$userId")
        }
        catch (e : Exception){}
    }
}