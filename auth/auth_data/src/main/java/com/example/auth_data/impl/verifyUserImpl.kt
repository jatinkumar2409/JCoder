package com.example.auth_data.impl

import android.util.Log
import com.example.auth_domain.repo.verifyUser
import com.example.utils.generic.httpClient
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

class verifyUserImpl() : verifyUser {
    val client = httpClient(socketTimeout = 30000L , connectTimeout = 12000L , requestTimeout = 30000L)
    override suspend fun verifyUser(idToken: String, onSucess : () -> Unit , onError : (String) -> Unit){
        try {
            val response = client.post("/addUser") {
                contentType(ContentType.Application.Json)
                setBody(Token(idToken))
            }
            if (response.status.isSuccess()){
                onSucess()
            }
            else{
                onError("User not verified")
            }
        }catch (e : Exception){
            Log.d("taggggg" , e.message.toString())
            onError(e.message.toString())
        }
    }
}
@Serializable
data class Token(val token : String)