package com.example.network.follow

import com.example.utils.dataModels.Follow
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class followAccount {
    val client = httpClient(socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L)

    suspend fun followAccount(follow : Follow , token : String) : Result<Boolean>{
        try {
            val response = client.post("/followAccount?token=$token"){
                contentType(ContentType.Application.Json)
                setBody(follow)
            }
            if (response.status.isSuccess()) return Result.Success(true)
            else return Result.Failure("Something went wrong")

        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }
    suspend fun unFollowAccount(follow : Follow , token : String) : Result<Boolean>{
        try {
            val response = client.post("/unFollowAccount?token=$token"){
                    contentType(ContentType.Application.Json)
                    setBody(follow)
        }
            if (response.status.isSuccess()) return Result.Success(true)
            else return Result.Failure("Something went wrong")
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }
}