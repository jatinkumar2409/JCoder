package com.example.account_data.impls.userDetails

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.account_domain.repo.userDetails.userDetails
import com.example.utils.dataModels.Result
import com.example.utils.dataModels.User
import com.example.utils.dtos.UserDTO
import com.example.utils.generic.httpClient
import com.example.utils.postUtils.ImageCompresser
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable

class userDetailsImpl : userDetails{
    private val client = httpClient(
        socketTimeout = 60000L , connectTimeout = 12000L , requestTimeout = 60000L
    )
    override suspend fun getUser(uid: String , currentUser : String): Result<UserDTO>{
        try {
            val response = client.get("/getUser?user_id=$uid&currentUser=$currentUser").body<UserDTO>()
            return Result.Success(response)
        } catch (e : Exception){
            Log.d("tag234" , "Excpetion is ${e.message}")
            return Result.Failure(e.message.toString())
    }
    }

    override suspend fun updateUser(name : String? , bio : String? , token : String): Result<Boolean>{
        try{
            Log.d("tag" , "update user is running with name $name and bio $bio")
            val response = client.post("/updateUser/data"){
                contentType(ContentType.Application.Json)
               setBody(UpdateUserObject(name , bio ,token))
            }
            Log.d("tag" , "Response status is ${response.status}")
            if (response.status.isSuccess()){
                return Result.Success(true)
            }
            return Result.Failure(response.body())
        }catch (e : Exception){
            Log.d("tag" , "Exception at updateUser is ${e.message}")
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
@Serializable
private data class UpdateUserObject(val name : String? , val bio : String? , val token : String)