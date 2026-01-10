package com.example.network.postLike

import com.example.utils.dataModels.Like
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class changePostLikeStatus {
 val client = httpClient(
         socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    suspend fun changePostLikeStatus(like : Like , status : Boolean) : Result<Boolean>{
        try {
            val response = client.post("/changePostLikeStatus?status=$status"){
                contentType(ContentType.Application.Json)
                setBody(like)
            }
            if (response.status.isSuccess()) return Result.Success(true)
            return Result.Failure("Something went wrong")
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }
}