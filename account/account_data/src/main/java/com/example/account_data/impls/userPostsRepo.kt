package com.example.account_data.impls

import com.example.account_domain.repo.userDetails.userPosts
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.generic.httpClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.URLProtocol
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class userPostsImpl : userPosts {
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getPosts(uid : String): Result<List<Post>>{
           try {
               val response = client.get("/getPosts?uid=$uid")
               if (response.status.isSuccess()){
                   return Result.Success(response.body())
               }
               else{
                   return Result.Failure(response.body())
               }
           }catch (e : Exception){
               return Result.Failure(e.message.toString())
           }
    }

}