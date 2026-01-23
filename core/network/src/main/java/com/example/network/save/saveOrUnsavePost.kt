package com.example.network.save

import android.util.Log
import com.example.utils.dataModels.Result
import com.example.utils.dtos.PostDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess

class saveOrUnsavePost{
    val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    suspend fun saveOrUnsavePost(postId : String , userId : String ,status : Boolean) : Result<Boolean>{
        Log.d("tag" , "save post is called and postId is $postId , and userId is $userId and status is $status")
         try {
             val response = client.get("/saveOrUnsavePost?postId=$postId&userId=$userId&status=$status")
             if (response.status.isSuccess()) return Result.Success(true)
             return Result.Failure("Something went wrong")
         }catch ( e : Exception){
             Log.d("tag" , "save post exception is ${e.message}")
             return Result.Failure(e.message.toString())
         }
    }
}