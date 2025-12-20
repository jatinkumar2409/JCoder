package com.example.auth_data.impl

import com.example.auth_domain.repo.verifyUser
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

class verifyUserImpl(private val client: HttpClient) : verifyUser {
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
            onError(e.message.toString())
        }
    }
}
@Serializable
data class Token(val token : String)