package com.example.singlepost_data.impls

import com.example.singlepost_domain.repo.singlePostRepo
import com.example.utils.dtos.PostDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class singlePostImpl() : singlePostRepo {
    private val client = httpClient(
        socketTimeout = 15_000 , connectTimeout = 12_000 , requestTimeout = 15_000
    )
    override suspend fun loadPost(postId: String ,userId : String) : PostDTO {
        try {
            val response = client.get("/getPost?postId=$postId&userId=$userId").body<PostDTO>()
            return response
        }catch (e : Exception){
            throw e
        }
    }
}