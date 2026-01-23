package com.example.account_data.impls.userDetails

import com.example.account_domain.repo.userDetails.userPosts
import com.example.utils.dtos.PostDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class userPostsImpl : userPosts {
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getPosts(uid : String , page : Int): List<PostDTO>{
           try {
               val response = client.get("/getPosts?uid=$uid&page=$page")
                   return response.body()

           }catch (e : Exception){
               throw e
           }
    }

}