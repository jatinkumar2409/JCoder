package com.example.search_data.impls

import com.example.search_domain.repos.searchRepo
import com.example.utils.dataModels.FeedCursor
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.FeedDTO
import com.example.utils.dtos.RequestDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.lang.Exception

class searchRepoImpl() : searchRepo {
    val client = httpClient(socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 60_000)
    override suspend fun searchPosts(query: String, feedCursor : FeedCursor? , token : String): FeedDTO{
        try {
            val response = client.post("/searchPosts?query=$query"){
                contentType(ContentType.Application.Json)
                setBody(RequestDTO(feedCursor , token))
            }
            return response.body<FeedDTO>()
        }catch (e : Exception){
            throw e
        }
    }

    override suspend fun searchUsers(query: String): Result<List<User>>{
        try {
            val response = client.get("/searchUsers?query=$query")
            return Result.Success(response.body<List<User>>())
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }

}