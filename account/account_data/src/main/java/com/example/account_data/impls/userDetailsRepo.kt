package com.example.account_data.impls

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.animation.core.rememberTransition
import com.example.account_domain.repo.userDetails.userDetails
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.generic.httpClient
import com.example.utils.postUtils.ImageCompresser
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class userDetailsImpl : userDetails{
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getUser(uid: String): Result<User> {
        try {
            val response = client.get("/getUser?user_id=$uid").body<User>()
            return Result.Success(response)
        } catch (e : Exception){
            Log.d("tag234" , "Excpetion is ${e.message}")
            return Result.Failure(e.message.toString())
    }
    }

    override suspend fun updateUser(user: User): Result<Boolean> {
        try{
            val response = client.post("/updateUser"){
                setBody(user)
            }
            if (response.status.isSuccess()){
                return Result.Success(true)
            }
            return Result.Failure(response.body())
        }catch (e : Exception){
            return Result.Failure(e.message.toString())
        }
    }

    override suspend fun updateImage(uri: Uri , token : String , context: Context): Result<String> {
        val compressedImage = ImageCompresser.compressImages(context , listOf(uri)).first()
        try {
            val response = client.post("/updateUser/image"){
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("token" , token)
                            append("image", compressedImage.readBytes() , headers = Headers.build {
                                append(HttpHeaders.ContentDisposition , "form-data; name=\"images\"; filename=\"${compressedImage.name}.jpg\"")
                                append(HttpHeaders.ContentType , ContentType.Image.JPEG.toString())
                            })
                        }
                    )
                )
            }
            if (response.status.isSuccess()){
                return Result.Success(response.body())
            }
            return Result.Failure(response.body())
        }catch (e : java.lang.Exception){
            Log.d("tag12",  "Excpetion in setting profile is ${e.message}")
            return Result.Failure(e.message.toString())

        }
    }

}