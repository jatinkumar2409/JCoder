package com.example.network.deletePost

import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.request.get
import io.ktor.http.isSuccess

class deletePost {
    private val client = httpClient(
        socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 15_000
    )
    suspend fun delete(postId : String , token : String) : Result<Boolean>{
        try {
            return Result.Success(client.get("/deletePost?postId=$postId&token=$token").status.isSuccess())
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }
}