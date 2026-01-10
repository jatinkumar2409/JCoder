package com.example.feed_module.impls

import android.util.Log
import com.example.feed_domain.repo.loadFeedData
import com.example.utils.dataModels.FeedCursor
import com.example.utils.dataModels.Post
import com.example.utils.dataModels.Result
import com.example.utils.dtos.FeedDTO
import com.example.utils.dtos.RequestDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class feedDataImpl : loadFeedData {
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getFeedData(token : String , cursor : FeedCursor?): FeedDTO{
        Log.d("tag34" , "I am running")
            return try {
                 val response = client.post("/generateFeed"){
                    contentType(ContentType.Application.Json)
                     setBody(RequestDTO(cursor , token))
                 }
                Log.d("tag34" , "getFeedData: ${response.body<FeedDTO>()}")
              response.body<FeedDTO>()
            }catch (e : Exception){
                Log.d("tag34" , e.message.toString())
               throw e
            }
    }
}