package com.example.network.saveToken

import com.example.utils.dtos.TokenDTO
import com.example.utils.generic.httpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class saveFcmToken {
    val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    suspend fun saveFcmToken(tokenDTO: TokenDTO){
        try {
            val response = client.post("/saveFcmToken") {
                contentType(ContentType.Application.Json)
                setBody(tokenDTO)
            }
        }catch (e : Exception){
            println(e.message)
        }
    }

    suspend fun deleteFcmToken(deviceId : String){
        try{
            client.get("/deleteFcmToken?deviceId=$deviceId")
        }
        catch (e : Exception){
            println(e.message)
        }
    }
}