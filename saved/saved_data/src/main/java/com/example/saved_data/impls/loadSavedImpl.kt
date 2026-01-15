package com.example.saved_data.impls

import com.example.saved_domain.repos.loadSaved
import com.example.utils.dtos.PostDTO
import com.example.utils.generic.httpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable

class loadSavedImpl() : loadSaved {
    private val client = httpClient(socketTimeout = 30000L , connectTimeout = 12000L , requestTimeout = 30000L)
    override suspend fun loadSavedPosts(
        page: Int ,
        token : String
    ): List<PostDTO> {
       try {
           val response = client.post("/loadSavedPosts"){
            contentType(ContentType.Application.Json)
            setBody(SavePostDTO(page , token))
           }
          return response.body<List<PostDTO>>()
       }
       catch (e : Exception){
          throw e
       }
    }
}
@Serializable
data class SavePostDTO(
    val page : Int ,
    val token : String
)